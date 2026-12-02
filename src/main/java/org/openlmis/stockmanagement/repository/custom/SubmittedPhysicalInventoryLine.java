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

package org.openlmis.stockmanagement.repository.custom;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Typed carrier for one counted product (and lot) of a submitted physical inventory, with what is
 * needed to order the inventory against a movement on the stock card.
 */
@Getter
@AllArgsConstructor
public class SubmittedPhysicalInventoryLine {

  private final UUID physicalInventoryId;
  private final LocalDate occurredDate;
  private final String documentNumber;
  // Processed date of the inventory's stock event; null when the inventory has none.
  private final ZonedDateTime processedDate;
  private final UUID orderableId;
  private final UUID lotId;

  /**
   * Builds a line from a row of
   * {@code PhysicalInventoriesRepository.findSubmittedLineRowsOfOrderablesFrom}: inventory id,
   * occurred date, document number, processed date, orderable id and lot id, ids as text.
   *
   * @param row the native query row.
   * @return the line.
   */
  public static SubmittedPhysicalInventoryLine fromRow(Object[] row) {
    Timestamp processedDate = (Timestamp) row[3];
    return new SubmittedPhysicalInventoryLine(
        UUID.fromString((String) row[0]),
        ((Date) row[1]).toLocalDate(),
        (String) row[2],
        processedDate == null
            ? null
            : ZonedDateTime.ofInstant(processedDate.toInstant(), ZoneOffset.UTC),
        UUID.fromString((String) row[4]),
        row[5] == null ? null : UUID.fromString((String) row[5]));
  }
}
