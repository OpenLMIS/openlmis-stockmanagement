/*
 * This program is part of the OpenLMIS logistics management information system platform software.
 * Copyright © 2017 VillageReach
 *
 * This program is free software: you can redistribute it and/or modify it under the terms
 * of the GNU Affero General Public License as published by the Free Software Foundation, either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Affero General Public License for more details. You should have received a copy of
 * the GNU Affero General Public License along with this program. If not, see
 * http://www.gnu.org/licenses.  For additional information contact info@OpenLMIS.org.
 */

package org.openlmis.stockmanagement.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.openlmis.stockmanagement.domain.event.StockEvent;
import org.openlmis.stockmanagement.domain.event.StockEventLineItem;
import org.openlmis.stockmanagement.dto.StockCardDto;
import org.openlmis.stockmanagement.dto.StockCardLineItemDto;
import org.openlmis.stockmanagement.dto.StockEventCancellationLineErrorDto;
import org.openlmis.stockmanagement.dto.StockEventHistoryDto;
import org.openlmis.stockmanagement.dto.StockEventLineDetailDto;
import org.openlmis.stockmanagement.dto.referencedata.UserDto;
import org.openlmis.stockmanagement.exception.ResourceNotFoundException;
import org.openlmis.stockmanagement.i18n.MessageKeys;
import org.openlmis.stockmanagement.i18n.MessageService;
import org.openlmis.stockmanagement.repository.StockCardLineItemRepository;
import org.openlmis.stockmanagement.repository.StockEventsRepository;
import org.openlmis.stockmanagement.repository.custom.StockEventLineItemAggregate;
import org.openlmis.stockmanagement.repository.custom.StockEventSearchParams;
import org.openlmis.stockmanagement.service.referencedata.UserReferenceDataService;
import org.openlmis.stockmanagement.util.Message;
import org.openlmis.stockmanagement.web.Pagination;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class StockEventsService {

  private static final Logger LOGGER = LoggerFactory.getLogger(StockEventsService.class);

  @Autowired
  private StockEventsRepository stockEventsRepository;

  @Autowired
  private UserReferenceDataService userReferenceDataService;

  @Autowired
  private StockCardLineItemRepository stockCardLineItemRepository;

  @Autowired
  private StockCardService stockCardService;

  @Autowired
  private PermissionService permissionService;

  @Autowired
  private StockEventCancelValidationService cancelValidationService;

  @Autowired
  private MessageService messageService;

  /**
   * Searches issue/receive stock events matching the params and maps them to history rows.
   */
  public Page<StockEventHistoryDto> search(StockEventSearchParams params, Pageable pageable) {
    Page<StockEvent> page = stockEventsRepository.search(params, pageable);
    List<StockEvent> events = page.getContent();

    Map<UUID, StockEventLineItemAggregate> aggregates = aggregateLineItems(events);

    List<StockEventHistoryDto> dtos = events.stream()
        .map(event -> toHistoryDto(event, aggregates.get(event.getId())))
        .collect(Collectors.toList());
    populateUsernames(dtos);

    return new PageImpl<>(dtos, pageable, page.getTotalElements());
  }

  private Map<UUID, StockEventLineItemAggregate> aggregateLineItems(List<StockEvent> events) {
    Set<UUID> eventIds = events.stream()
        .map(StockEvent::getId)
        .collect(Collectors.toSet());

    if (eventIds.isEmpty()) {
      return Collections.emptyMap();
    }

    return stockEventsRepository.aggregateLineItemsByEventIds(eventIds).stream()
        .collect(Collectors.toMap(
            StockEventLineItemAggregate::getStockEventId, Function.identity()));
  }

  private StockEventHistoryDto toHistoryDto(StockEvent event,
      StockEventLineItemAggregate aggregate) {
    StockEventHistoryDto dto = StockEventHistoryDto.newInstance(event);
    if (aggregate == null) {
      dto.setEntriesCount(0);
      dto.setReversible(false);
    } else {
      dto.setEntriesCount(aggregate.getEntriesCount());
      dto.setOccurredDate(aggregate.getOccurredDate());
      dto.setReversible(
          event.getEventOrigin() != null && aggregate.getOriginalEntriesCount() > 0);
    }
    return dto;
  }

  private void populateUsernames(List<StockEventHistoryDto> dtos) {
    Set<UUID> userIds = dtos.stream()
        .map(StockEventHistoryDto::getUserId)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());

    if (userIds.isEmpty()) {
      return;
    }

    Map<UUID, String> usernames = userReferenceDataService.findUsersByIds(userIds).stream()
        .collect(Collectors.toMap(UserDto::getId, UserDto::getUsername));

    dtos.forEach(dto -> dto.setUsername(usernames.get(dto.getUserId())));
  }

  /**
   * Returns the line items of a single stock event (the transaction detail view), with stock
   * on hand and resolved names, paginated.
   *
   * @param stockEventId the stock event id.
   * @param pageable     pagination.
   * @return a page of detail rows.
   */
  public Page<StockEventLineDetailDto> findStockEventLineItems(UUID stockEventId,
      Pageable pageable) {
    StockEvent event = stockEventsRepository.findById(stockEventId)
        .orElseThrow(() -> new ResourceNotFoundException(
            new Message(MessageKeys.ERROR_STOCK_EVENT_NOT_FOUND, stockEventId)));

    permissionService.canViewStockCard(event.getProgramId(), event.getFacilityId());

    List<UUID> cardIds = stockCardLineItemRepository.findStockCardIdsByOriginEvent(stockEventId);

    // Cards are resolved in one batch (stock on hand and names), then ordered to match the
    // stockEvent.jrxml report (ORDER BY o.code, l.lotcode NULLS FIRST, rs.rn DESC): by product
    // code, then lot code (nulls first), with the card id only as a final deterministic
    // tiebreaker. Only the line items belonging to this event are kept.
    Comparator<StockCardDto> byProductThenLot = Comparator
        .comparing((StockCardDto card) -> card.getOrderable().getProductCode(),
            Comparator.nullsLast(Comparator.naturalOrder()))
        .thenComparing(card -> card.getLot() == null ? null : card.getLot().getLotCode(),
            Comparator.nullsFirst(Comparator.naturalOrder()))
        .thenComparing(StockCardDto::getId);
    List<StockEventLineDetailDto> details = new ArrayList<>();
    stockCardService.findStockCardsByIds(cardIds).stream()
        .sorted(byProductThenLot)
        .forEach(card -> {
          List<StockCardLineItemDto> items = card.getLineItems().stream()
              .filter(lineItem -> stockEventId.equals(lineItem.getOriginEventId()))
              .collect(Collectors.toList());
          // Present newest-first to match the stock card view
          Collections.reverse(items);
          items.forEach(lineItem ->
              details.add(StockEventLineDetailDto.newInstance(card, lineItem)));
        });

    Page<StockEventLineDetailDto> page = Pagination.getPage(details, pageable);
    addCancellability(event, page.getContent());
    return page;
  }

  // Tells, for each row, whether its line item can still be cancelled and, if not, why, by the
  // rules the cancel endpoint applies. A row without a link to its stock event line item was
  // recorded before cancelling was introduced and cannot be selected for cancellation at all. A
  // row linked to a line item the event does not have is a data inconsistency: it is logged and
  // reported as not found.
  private void addCancellability(StockEvent event, List<StockEventLineDetailDto> rows) {
    Map<UUID, StockEventLineItem> eventLineItems = event.getLineItems().stream()
        .collect(Collectors.toMap(StockEventLineItem::getId, Function.identity()));
    List<StockEventLineItem> linked = rows.stream()
        .map(StockEventLineDetailDto::getStockEventLineItemId)
        .filter(Objects::nonNull)
        .distinct()
        .map(eventLineItems::get)
        .filter(Objects::nonNull)
        .collect(Collectors.toList());
    Map<UUID, StockEventCancellationLineErrorDto> errors =
        cancelValidationService.evaluate(event, linked);

    for (StockEventLineDetailDto row : rows) {
      UUID lineItemId = row.getStockEventLineItemId();
      Message message;
      StockEventCancellationLineErrorDto error;
      if (lineItemId == null) {
        message = new Message(MessageKeys.ERROR_EVENT_LINE_ITEM_RECORDED_BEFORE_REVERSAL);
        error = new StockEventCancellationLineErrorDto(null,
            MessageKeys.ERROR_EVENT_LINE_ITEM_RECORDED_BEFORE_REVERSAL, null, null);
      } else if (!eventLineItems.containsKey(lineItemId)) {
        LOGGER.warn("Stock card line item of stock event {} points at line item {},"
            + " which the event does not have", event.getId(), lineItemId);
        message = new Message(MessageKeys.ERROR_EVENT_LINE_ITEM_NOT_FOUND, lineItemId,
            event.getId());
        error = new StockEventCancellationLineErrorDto(lineItemId,
            MessageKeys.ERROR_EVENT_LINE_ITEM_NOT_FOUND, null, null);
      } else {
        error = errors.get(lineItemId);
        message = error == null ? null : new Message(error.getMessageKey());
      }
      if (error != null) {
        error.setMessage(messageService.localize(message).getMessage());
      }
      row.setCancellable(error == null);
      row.setCancellationError(error);
    }
  }

  /**
   * Returns the history header of a single stock event (the transaction detail header). The DTO
   * has the same shape as the rows returned by {@link #search}, so the detail header stays
   * consistent with the list. Unlike the list, the header is reversible only when at least one
   * line item passes the cancellation rules, so the detail view offers the Reverse action only
   * when something can really be cancelled.
   *
   * @param stockEventId the stock event id.
   * @return the history row for the event.
   */
  public StockEventHistoryDto findStockEvent(UUID stockEventId) {
    StockEvent event = stockEventsRepository.findById(stockEventId)
        .orElseThrow(() -> new ResourceNotFoundException(
            new Message(MessageKeys.ERROR_STOCK_EVENT_NOT_FOUND, stockEventId)));

    permissionService.canViewStockCard(event.getProgramId(), event.getFacilityId());

    Map<UUID, StockEventLineItemAggregate> aggregates =
        aggregateLineItems(Collections.singletonList(event));
    StockEventHistoryDto dto = toHistoryDto(event, aggregates.get(event.getId()));
    if (Boolean.TRUE.equals(dto.getReversible())) {
      dto.setReversible(cancelValidationService.hasCancellableLine(event));
    }
    populateUsernames(Collections.singletonList(dto));

    return dto;
  }
}
