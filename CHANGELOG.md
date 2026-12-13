5.4.4-SNAPSHOT (WIP)
==================

Improvements:
* [OLMIS-8433](https://openlmis.atlassian.net/browse/OLMIS-8433): `GET /api/v2/stockCardSummaries` returns products with the same number of stock cards in a fixed order, by product code, instead of the order in which referencedata returned them. The stock card summaries endpoint for external integrations orders such products by product code, then program code. Paging through the summaries no longer repeats or skips a product, and the order is the same with and without `nonEmptyOnly`.

5.4.3 / 2026-12-10
==================

Improvements:
* [OLMIS-8377](https://openlmis.atlassian.net/browse/OLMIS-8377): `GET /api/v2/stockCardSummaries` with `nonEmptyOnly=true` (and the stock card summaries endpoint for external integrations) asks referencedata only for the approved products and orderable fulfills of the orderables that have stock cards at the facility, instead of the whole program catalogue; the summaries are unchanged. A request without `programId` no longer fails with HTTP 403 because of a program without any stock card at the facility that the user may not view. Orderable fulfills are requested only for commodity types, the only products that other products can fulfill, and not at all when no approved product matches.
* [OLMIS-8439](https://openlmis.atlassian.net/browse/OLMIS-8439): `GET /api/stockCardRangeSummaries` and `GET /api/v2/stockCardSummaries` (without `nonEmptyOnly` or `lotCode`) load only the stock cards of the requested or approved orderables and of the orderables that fulfill them, instead of every stock card of the facility with its full line item history; the summaries are unchanged. Such a v2 request also checks the view right for the requested programs.

Bug fixes:
* [OLMIS-8409](https://openlmis.atlassian.net/browse/OLMIS-8409): `GET /api/stockEvents/{id}` reports `reversible` only when a line item can still be cancelled, and `GET /api/stockEvents/{id}/lineItems` tells for each line item whether it can be cancelled and why. `POST /api/stockEvents/{id}/cancel` refuses line items recorded before cancellations were introduced (new message key `stockmanagement.error.event.lineItem.recordedBeforeReversal`). Improved performance of query for physical inventories that block a cancellation.
* [OLMIS-8383](https://openlmis.atlassian.net/browse/OLMIS-8383): The physical inventory error for a duplicated product and lot names them (product code, name and lot code) instead of showing an internal object reference.
* [OLMIS-5784](https://openlmis.atlassian.net/browse/OLMIS-5784): The printed stock card shows the same reason rows as the stock card page for physical inventories: one row per adjustment reason, or "Physical Inventory" in the report's language when there are none, instead of Overstock, Understock or Balance adjustment.

5.4.2 / 2026-10-16
==================

Bug fixes:
* [OLMIS-8397](https://openlmis.atlassian.net/browse/OLMIS-8397): `POST /api/validReasons` without `hidden` creates the assignment as shown (`hidden = false`) again instead of answering HTTP 500. Regression from 5.4.0.
* [OLMIS-8396](https://openlmis.atlassian.net/browse/OLMIS-8396): Releases are published to Maven Central from their own staging repository, with the POM description that Central requires. Only X.Y.Z releases built on master are published; release candidates upload nothing. A Maven publishing failure marks the build unstable and does not stop the Docker image.
* [OLMIS-8401](https://openlmis.atlassian.net/browse/OLMIS-8401): Stock event print: a product with several versions prints once, with the details of its latest version, instead of once per version. When a product code, product name or translated pack size label wraps, all cells of the product row grow together, so the borders stay aligned and long codes and names print in full. The vertical lines of the column header and the product row no longer disappear at some zoom levels; physical inventory print: long product codes, product names and lot codes wrap inside their rows instead of being cut off. A product header is no longer printed alone at the bottom of a page; it moves to the next page together with its first row.
* [OLMIS-8405](https://openlmis.atlassian.net/browse/OLMIS-8405): A service whose health check fails stays registered in Consul. Consul no longer removes it after 10 minutes in the critical state. The service registers only once, at startup, so after a removal nginx answered HTTP 502 for it until the container was restarted, even when the service itself had recovered. The health check keeps running and still reports the critical state.

5.4.1 / 2026-10-05
==================
* [OLMIS-8369](https://openlmis.atlassian.net/browse/OLMIS-8369): Stock card range summaries skip the unused stock on hand lookup per stock card and query stock on hand history only for stock cards of the requested orderables.

5.4.0 / 2026-09-28
==================

* [OLMIS-8364](https://openlmis.atlassian.net/browse/OLMIS-8364): Physical inventory print: bold values and headings no longer render with an extra fake-bold stroke, table borders are 0.5pt so they no longer alternate between thin and thick on screen, and the column header row is aligned with the table.
* [OLMIS-8350](https://openlmis.atlassian.net/browse/OLMIS-8350): Quantities in packs now print in the format the stock views use, `0 ( +79 )` instead of `0 (+79)`, and a negative remainder no longer prints a stray plus sign (`0 ( -5 )`). Applies to the stock card, stock card summary, stock event and physical inventory reports.
* [SELV3-842](https://openlmis.atlassian.net/browse/SELV3-842) Added Transaction History view with new endpoints `GET /api/stockEvents` and `GET /api/stockEvents/{id}/lineItems`, plus a document number column on the stock card bin card report
* [OLMIS-8206](https://openlmis.atlassian.net/browse/OLMIS-8206): Serialized concurrent stock events per facility and program, stock on hand is now recalculated in place.
  * **Note:** the migration de-duplicates `calculated_stocks_on_hand` and makes `(stockcardid, occurreddate)` unique, so duplicate rows are dropped.
* [OLMIS-8310](https://openlmis.atlassian.net/browse/OLMIS-8310): The lot-without-trade-item error now names the product.
* [SELV3-856](https://openlmis.atlassian.net/browse/SELV3-856): Added `ADJUSTMENT` to the event origins, so a blank origin filter also returns reversing adjustments.
* [ODRC-120](https://openlmis.atlassian.net/browse/ODRC-120): Valid source and destination payloads now carry `geoLevelAffinityId`.
* [MW-1471](https://openlmis.atlassian.net/browse/MW-1471): Exposed the Prometheus metrics endpoint at `/actuator/prometheus`.
* [SELV3-876](https://openlmis.atlassian.net/browse/SELV3-876): Reason, source and destination now print as `Name: free text` in the stock card and stock event reports, matching the stock views. The stock card previously used `Name : free text` and the stock event `Name (free text)`, and both emitted a stray separator when the free text was empty or the name absent. Both now render through `report.pattern.labelledValue`, so the report translation bundle must carry that key.
* [OLMIS-8101](https://openlmis.atlassian.net/browse/OLMIS-8101): Requisition 2nd Approval performance improvements. Reworked stock event processing (`POST /api/stockEvents`): event line items are grouped per stock card and each card is flushed and cleared in turn. Stock card, physical inventory and adjustment associations are now fetched lazily.
  * **Note:** the JDBC URL now appends `reWriteBatchedInserts=true`. A deployment whose `DATABASE_URL` already carries its own query string will produce a malformed URL with two `?`. `DATABASE_URL` is expected to be a bare JDBC URL. If you need your own JDBC parameters, leave `DATABASE_URL` bare and instead set `SPRING_DATASOURCE_URL` to the complete URL, which overrides this property; carry `stringtype=unspecified` and `reWriteBatchedInserts=true` across when you do.
  * Added Hibernate tuning properties: `jdbc.batch_size=20`, `default_batch_fetch_size=32` (collapses the now-lazy collection loads into batched `IN` queries).
  * Added index `phys_inv_adj_stock_event_item_idx` on `physical_inventory_line_item_adjustments(stockeventlineitemid)`, completing the foreign-key indexes on that table.
  * Reason tags are now held as an unordered set, so the `tags` array in reason payloads is no longer returned in a stable order.
* [SELV3-874](https://openlmis.atlassian.net/browse/SELV3-874): The StockEventLineDetailDto now carries `reasonFreeText`, `sourceFreeText` and `destinationFreeText`.
* [SELV3-873](https://openlmis.atlassian.net/browse/SELV3-873): The StockEventHistoryDto now carries `facilityId` and `programId`.
* [SELV3-868](https://openlmis.atlassian.net/browse/SELV3-868): A cancellation is now dated on the movement it cancels rather than the current date, fixing the stockout days and consumption reported for the period. The negative-stock check is consequently stricter: stock already issued can no longer be un-received.
* [SELV3-869](https://openlmis.atlassian.net/browse/SELV3-869): Extended `POST /api/stockEvents/{id}/cancel` to adjustment line items, reversed by an adjustment of the opposite reason type. Cancel reasons gained a scope tag (`cancelMovement` / `cancelAdjustment`) plus a `Cancelled debit adjustment` / `Cancelled credit adjustment` pair, and only line items of an issue, receive or adjustment event are cancellable.
* [SELV3-863](https://openlmis.atlassian.net/browse/SELV3-863): Show a localized "Adjustment" transaction type in the stock event report for adjustment stock events instead of the raw event origin value.
* [OLMIS-8288](https://openlmis.atlassian.net/browse/OLMIS-8288): Stock event line items may address a lot by a `lot` object (`lotCode` + `expirationDate`) instead of a `lotId`; the two are mutually exclusive. During event processing the code is resolved against existing lots for the line's trade item and reused, or, for receiving and physical inventory movements, the lot is created in the reference data service under the stockmanagement service account and marked active. Issues and adjustments must reference existing lots. Lot codes are bounded to the GS1 AI(10) contract. Existing `lotId` submissions behave exactly as before. Known limitation: a lot created in-flow is not rolled back if the event subsequently fails validation, so it can remain as an active zero-stock lot; a resubmitted event reuses it (idempotent).
* [OLMIS-8224](https://openlmis.atlassian.net/browse/OLMIS-8224) Jasper Report translations improvements
  * Added the migration for `physicalInventory.jrxml` (translation keys update)
  * A failure of the report service is surfaced. The stock card, stock card summary, stock event and physical inventory print endpoints previously answered `200` with an empty body when `POST /api/reports/generate` failed, which reached the user as a blank PDF.
  * Translated labels wrap instead of being cut off. The Portuguese stock card rendered three different fields identically as `Código do`, and in Spanish and Portuguese the page number disappeared from the stock card and stock card summary footers, leaving `Página    de 3`.
  * The stock card summary page-number field was widened so `Página 1` fits on one line. At 40px it wrapped instead of being cut off, leaving `Página` on the footer line and the digit alone on a second line 3px above the bottom edge of the sheet, inside the unprintable margin.
  * The stock card page header no longer pairs a label with the wrong value. Its labels stretch and float while the values next to them do not, and Jasper only floats an element when something above it overlaps horizontally, so the label column slid down and the value column stayed put: in French, Spanish and Portuguese `Code de l'établissement:` came to rest beside the lot code and `Code du programme:` beside the expiry date. The header rows are now at a fixed position with a 30px pitch and the labels are wide enough for the translations, so a label and its value always share a line.
  * The stock card `Stock on Hand:` label no longer prints over its own value. The label box (x=490, width 40) overlapped the value box (x=520) by 10px, which was harmless in English and destructive in Spanish, where `Existencias` reaches 6.5px into the figure. The value also extended 5px past the right edge of the page.
  * The stock card summary title no longer gets overprinted when the injected global header wraps onto a second line.
* [SELV3-861](https://openlmis.atlassian.net/browse/SELV3-861): Resolve the "Reversing"/"Reversed by" cancellation cross-links on stock read DTOs and expose a stable `stockEventLineItemId` on the stock card and transaction-history line items, backed by a new `origineventlineitemid` column recording the stock event line item each stock card line item was created from. The column is populated for movements recorded from this version onward; movements recorded earlier have no stable line identifier and therefore cannot be cancelled through the reversal flow.
* [SELV3-858](https://openlmis.atlassian.net/browse/SELV3-858): Added `POST /api/stockEvents/{id}/cancel` endpoint to cancel selected issue/receive line items. Introduces the `STOCK_EVENTS_CANCEL` right, a `reverseseventlineitemid` column on stock event line items, and cancel-tagged adjustment reasons. Cancellation creates a reversing adjustment stock event and recalculates stock on hand; the original event is preserved.
* [OLMIS-8198](https://openlmis.atlassian.net/browse/OLMIS-8198): Add packs support to stock card and stock card summary reports.
* [SELV3-849](https://openlmis.atlassian.net/browse/SELV3-849) Unified StockCardLineItem ordering on retrieval
* [SELV3-842](https://openlmis.atlassian.net/browse/SELV3-842) Added `GET /api/stockEvents/{id}` endpoint
* [SELV3-841](https://openlmis.atlassian.net/browse/SELV3-841) Added `GET /api/stockEvents/{id}/print` endpoint for generating PDF report for stock event transactions
* [OLMIS-8176](https://openlmis.atlassian.net/browse/OLMIS-8176): Added Pack Size to stock card, stock card summary, physical inventory and stock event reports.
* [OLMIS-8280](https://openlmis.atlassian.net/browse/OLMIS-8280) Fixed SonarCloud analysis failing on the deprecated Java 17 runtime by running it through the SonarQube scan action (on Java 21) instead of the Gradle plugin, and removed the now-unused Gradle sonar plugin and configuration.
* [OLMIS-8280](https://openlmis.atlassian.net/browse/OLMIS-8280) Removed the axios dependency from the Consul registration script, replacing it with the native Node `http` client (no more axios security advisories to track).
* [OLMIS-8280](https://openlmis.atlassian.net/browse/OLMIS-8280) Passed sonar.projectVersion (from the service version) to the SonarCloud analysis so New Code (Previous version) coverage is tracked correctly on master — completing the Java 21 migration.

5.3.1 / 2026-06-09
==================

Improvements:
* Stabilized consul registration and health checks
* [ODRC-24](https://openlmis.atlassian.net/browse/ODRC-24) Global header and translations implemented for reports
* [SELV3-748](https://openlmis.atlassian.net/browse/SELV3-748) Improved 'no permission' warning message
* [SELV3-839](https://openlmis.atlassian.net/browse/SELV3-839) New document number generation for issue and receive

5.3.0 / 2025-11-27
==================

Improvements:
* [OLMIS-8163](https://openlmis.atlassian.net/browse/OLMIS-8163): Stock card details now include user information
* [OE-99](https://openlmis.atlassian.net/browse/OE-99): Physical Inventory print now displays quantities in doses or packs
  * Added new optional parameter `showInDoses` to `/api/physicalInventories/print` (boolean, default: `true`)

Changes:
* Upgrade PostgreSQL JDBC driver to 42.6.2 for PostgreSQL 14 compatibility

5.2.1 / 2025-07-09
==================

Improvements:
* [SELV3-814](https://openlmis.atlassian.net/browse/SELV3-814): Added `POST /api/stockCards/deactivate` endpoint
  * Allows to deactivate a batch of stock cards

5.2.0 / 2025-03-31
==================

**Requires referencedata:15.3.0 or later**

Improvements:
* [OE-86](https://openlmis.atlassian.net/browse/OE-86): Added `/api/public/stockCardSummaries` endpoint
  * Equivalent to `/api/v2/stockCardSummaries`, tailored for external integrations
* [OE-87](https://openlmis.atlassian.net/browse/OE-87): Added `/api/public/stockEvents` endpoint
  * Equivalent to `/api/stockEvents`, tailored for external integrations
* [OLMIS-8135](https://openlmis.atlassian.net/browse/OLMIS-8135): Fetching valid sources and destinations now supports a list of programs as a parameter
* Minor coverage updates and code analysis improvements.

Bug Fixes:
* [OLMIS-8071](https://openlmis.atlassian.net/browse/OLMIS-8071): Stock-out days calculations (360-day calendar)
  * Fixed issue where a full month of stock-out was incorrectly counted as 29 days instead of 30
  * `endDate` taken from the period is now converted to an exclusive limit
    * Months with 31 days return **30** stock-out days when no stock is available
    * Months with 30 days return **30** stock-out days when no stock is available
    * Stock movements within a period:
      * Receiving stock on the **13th** and issuing on the **19th** in a **31-day month** results in **24** stock-out days
      * Receiving stock on the **13th** and issuing on the **19th** in a **30-day month** results in **24** stock-out days
    * A full **February** without stock is now counted as **30** days

5.1.12 / 19.11.2024
==================

Patch release with performance improvements.

Improvements:
* [SELV3-770](https://openlmis.atlassian.net/browse/SELV3-770): Improve performance of filtering for Valid Sources and
 Valid Destinations

5.1.11 / 31.10.2024
==================

Bug fixes:
* [OLMIS-8020](https://openlmis.atlassian.net/browse/OLMIS-8020): Fix issue where it was not possible to create a requisition 
when a program had `Enable Stock on Hand to populate from stock cards` flag checked

Improvements:
* [OLMIS-7895](https://openlmis.atlassian.net/browse/OLMIS-7895): Add demo data for BUQ and TB Monthly
* [OLMIS-7953](https://openlmis.atlassian.net/browse/OLMIS-7953): Improve some API calls performance
* [OIS-14](https://openlmis.atlassian.net/browse/OIS-14): Upgrade Transifex API version
* [OIS-48](https://openlmis.atlassian.net/browse/OIS-48): Update service base images to versions without known vulnerabilities
* [SELV3-718](https://openlmis.atlassian.net/browse/SELV3-718): Add filtering by geographic zone for valid sources and destinations

5.1.10 / 2024-04-19
==================

Bug fixes:
* [OLMIS-7910](https://openlmis.atlassian.net/browse/OLMIS-7910): Fixed wrong stock on hand on first Receive

5.1.9 / 2023-06-26
==================

Bug fixes:
* [OD-37](https://openlmis.atlassian.net/browse/OD-37): Fixed wrong stockout days calculation

5.1.8 / 2023-04-05
==================

Bug fixes:
* [OLMIS-7373](https://openlmis.atlassian.net/browse/OLMIS-7373): Fixed filtering by lot code in stock on hand
* [OLMIS-7711](https://openlmis.atlassian.net/browse/OLMIS-7711): Fixed wrong stockout days calculation

5.1.7 / 2022-10-07
==================

Bug fixes:
* [OLMIS-7577](https://openlmis.atlassian.net/browse/OLMIS-7577): Fixed issue with adjustment  not shown in requisition
* [OLMIS-7590](https://openlmis.atlassian.net/browse/OLMIS-7590): Fixed wrong stockOutDays calculation

5.1.6 / 2022-04-21
==================

Improvements:
* [OLMIS-7430](https://openlmis.atlassian.net/browse/OLMIS-7430): Add logic to set flag to inactive, filter all inactive items on physical inventory and stock on hand pages
* [OLMIS-7433](https://openlmis.atlassian.net/browse/OLMIS-7433): Add logic to set flag to active - on stock events
* [OLMIS-7568](https://openlmis.atlassian.net/browse/OLMIS-7568): Use openlmis/dev:7 and openlmis/service-base:6.1

Breaking changes:
* [OLMIS-7472](https://openlmis.atlassian.net/browse/OLMIS-7472): Upgrade postgres to v12

5.1.5 / 2021-12-13
==================

Bug fixes:
* [OLMIS-7442](https://openlmis.atlassian.net/browse/OLMIS-7442): Fix timeout on /api/validDestinations endpoint
* [OLMIS-7387](https://openlmis.atlassian.net/browse/OLMIS-7387): Fix pagination for filtered /api/validSources endpoint

5.1.4 / 2021-10-29
==================

Improvements:
* [OLMIS-7298](https://openlmis.atlassian.net/browse/OLMIS-7298): Added page and size parameters for /validSources and /validDestinations endpoints.
* [OLMIS-7370](https://openlmis.atlassian.net/browse/OLMIS-7370): Added flag for active/inactive for stock card.

5.1.3 / 2020-12-17
==================

Bug fixes:
* [OLMIS-7169](https://openlmis.atlassian.net/browse/OLMIS-7169): Fixed issue with not closing a connection after generating Jasper reports.

5.1.2 / 2020-11-16
==================

New functionality added in a backwards-compatible manner:
* [OLMIS-6911](https://openlmis.atlassian.net/browse/OLMIS-6911): Added extension points for AdjustmentReason FreeText and UnpackKit validators.
* [OLMIS-6954](https://openlmis.atlassian.net/browse/OLMIS-6954): Published Stock Management service to Maven.

Improvements:
* [OLMIS-6901](https://openlmis.atlassian.net/browse/OLMIS-6901): Updated StockCardSummaryV2Dto to include versioned object reference of orderable.
* [OLMIS-6899](https://openlmis.atlassian.net/browse/OLMIS-6899): Physical Inventory submission will no longer accept drafts that are already marked as submitted in the database.

Bug fixes:
* [OLMIS-6848](https://openlmis.atlassian.net/browse/OLMIS-6848): Fixed NPE during sending notification of near expiry
* [OLMIS-6849](https://openlmis.atlassian.net/browse/OLMIS-6849): Fixed subject and content of the notification of near expiry


5.1.1 / 2020-06-01
==================

Bug fixes:
* [OLMIS-6860](https://openlmis.atlassian.net/browse/OLMIS-6860): Fixed duplicated Physical Inventory Line Items by reverting OLMIS-6574

5.1.0 / 2020-05-20
==================

New functionality added in a backwards-compatible manner:
* [OLMIS-6772](https://openlmis.atlassian.net/browse/OLMIS-6772): Update Spring Boot version to 2.x:
  * Spring Boot version is 2.2.2.
  * Flyway is at 6.0.8, new mechanism for loading Spring Security for OAuth2 (matching Spring Boot version), new versions for REST Assured, RAML tester, RAML parser, PowerMock, Mockito (so tests will pass) and Java callback mechanism has changed to a general handle() method.
  * Spring application properties for Flyway have changed.
  * Re-implement generation of Jasper reports.
  * Fix repository method signatures (findOne is now findById, etc.); additionally they return Optional.
  * Fix unit tests.
  * Fix integration tests.
  * API definitions require "Keep-Alive" header for web integration tests.

Bug fixes:
* [OLMIS-6853](https://openlmis.atlassian.net/browse/OLMIS-6853): Fixed missing products by reverting OLMIS-6614

5.0.2 / 2020-04-14
==================

Bug fixes:
* [OLMIS-6722](https://openlmis.atlassian.net/browse/OLMIS-6722): Fixed slow page load on Physical Inventory page by adding indexes to the database.
* [OLMIS-6679](https://openlmis.atlassian.net/browse/OLMIS-6679): Fixed Internal Server Error for GET /stockCardRangeSummaries by adding a new method.
* [OLMIS-6728](https://openlmis.atlassian.net/browse/OLMIS-6728): Fixed incorrect calculation of Stock on Hand.
* [OLMIS-6574](https://openlmis.atlassian.net/browse/OLMIS-6574): Fixed issues that Printed Stock on Hand report contained more products than were displayed on the Stock on hand screen and Physical Inventory screen:
    *the screens now display Stock Card Summaries of Orderables both with and without Identifiers.
* [OLMIS-6559](https://openlmis.atlassian.net/browse/OLMIS-6559): Fixed long product codes being cut in Physical Inventory printout.
* [OLMIS-6745](https://openlmis.atlassian.net/browse/OLMIS-6745): Fixed incorrect calculation of Stock on Hand for edge cases.

Improvements:
* [OLMIS-3490](https://openlmis.atlassian.net/browse/OLMIS-3490): Performance improvements of Validate step in stock event.
* [OLMIS-6759](https://openlmis.atlassian.net/browse/OLMIS-6759): Improved the error message when SoH is below zero.

5.0.1 / 2019-10-21
==================

Bug fixes:
* [OLMIS-6630](https://openlmis.atlassian.net/browse/OLMIS-6630): Fixed bug with retrieving stock card summaries.

5.0.0 / 2019-10-17
==================

Contract breaking changes:
* [OLMIS-6556](https://openlmis.atlassian.net/browse/OLMIS-6556): Add support for limiting sources and destinations
  * During work on this ticket parameters for /api/validSources and /api/validDestinations changed.

New functionality:
* [OLMIS-6368](https://openlmis.atlassian.net/browse/OLMIS-6368): Create SoH fact table.
* [OLMIS-6434](https://openlmis.atlassian.net/browse/OLMIS-6434): Calculated and populated Stock on Hand values to a new table.
* [OLMIS-6483](https://openlmis.atlassian.net/browse/OLMIS-6483): Added saving calculated SoH value while sensing stock event and using it during getting stock card info.
* [OLMIS-6558](https://openlmis.atlassian.net/browse/OLMIS-6558): Add new environment variable - PUBLIC_URL and use to for email generated links
* [OLMIS-6573](https://openlmis.atlassian.net/browse/OLMIS-6573): Added possibility to fetch all valid sources/destinations via API.

Improvements:
* [OLMIS-5569](https://openlmis.atlassian.net/browse/OLMIS-5569): Moved reason TRANSFER_IN from demo data to bootstrap data.
* [OLMIS-6408](https://openlmis.atlassian.net/browse/OLMIS-6408): Added pageable validator.
* [OLMIS-6474](https://openlmis.atlassian.net/browse/OLMIS-6474): Performance improvements of `GET /api/orderableFulfills` endpoint.
* [OLMIS-6564](https://openlmis.atlassian.net/browse/OLMIS-6564): Changed wiremock dependency configuration to avoid issue with HTTP response compression.
* [OLMIS-6614](https://openlmis.atlassian.net/browse/OLMIS-6614): Replaced multiple calls to reference data by one call to the `GET /api/orderableFulfills` endpoint.

Bug fixes:
* [OLMIS-6582](https://openlmis.atlassian.net/browse/OLMIS-6582): Changed wiremock dependency configuration to fix printing Physical Inventory.
* [OLMIS-6590](https://openlmis.atlassian.net/browse/OLMIS-6590): Fixed recalculating existing calculated stock on hand for physical inventory.

4.1.1 / 2019-05-27
==================

Improvements:
* [OLMIS-6335](https://openlmis.atlassian.net/browse/OLMIS-6335): Improved profiling for /api/v2/stockCardSummaries endpoint.

Bug fixes, security and performance improvements, also backwards-compatible:
* [OLMIS-6304](https://openlmis.atlassian.net/browse/OLMIS-6304): Fixed displaying product names in reports.
* [OLMIS-6531](https://openlmis.atlassian.net/browse/OLMIS-6531): Fix: only the newest version of a product is visible in the Physical Inventory printout.

4.1.0 / 2019-05-27
==================

New functionality added in a backwards-compatible manner:
* [OLMIS-3186](https://openlmis.atlassian.net/browse/OLMIS-3186): Add check for lots that are near expiry (6 months) and send notification.
* [OLMIS-682](https://openlmis.atlassian.net/browse/OLMIS-682): Unpack kits into stock.

Bug fixes, security and performance improvements, also backwards-compatible:
* [OLMIS-5544](https://openlmis.atlassian.net/browse/OLMIS-5544): Fixed issue with stockout notification being sent for some stock events incorrectly.
* [OLMIS-3210](https://openlmis.atlassian.net/browse/OLMIS-3210): Physical inventory PUT endpoint should create draft with given id from path.
* [OLMIS-6005](https://openlmis.atlassian.net/browse/OLMIS-6005): Moved searching for rights to avoild multiple requests for the same data.
* [OLMIS-4531](https://openlmis.atlassian.net/browse/OLMIS-4531): Added compressing HTTP POST responses.
* [OLMIS-6176](https://openlmis.atlassian.net/browse/OLMIS-6176): Added missing migration with Physical Inventory report.
* [OLMIS-6193](https://openlmis.atlassian.net/browse/OLMIS-6193): Fixed translations for stockout notifications.

4.0.0 / 2018-12-12
==================

Contract breaking changes:
* [OLMIS-4756](https://openlmis.atlassian.net/browse/OLMIS-4756): Can't change `type` or `category` for stock card line item reason on update.

Improvements:
* [OLMIS-4940](https://openlmis.atlassian.net/browse/OLMIS-4940): Ensured that the microservice gets system time zone from configuration settings on startup.
* [OLMIS-4295](https://openlmis.atlassian.net/browse/OLMIS-4295): Updated checkstyle to use newest google style.
* [OLMIS-5083](https://openlmis.atlassian.net/browse/OLMIS-5083): Added the correct date format in the message when date format error occurred.
* [OLMIS-4942](https://openlmis.atlassian.net/browse/OLMIS-4942): Added currency, number and date settings to application properties.
* [OLMIS-4943](https://openlmis.atlassian.net/browse/OLMIS-4943): Fixed Jasper reports to use service locale settings.
* [OLMIS-5635](https://openlmis.atlassian.net/browse/OLMIS-5635): Adjusted supervisory node structure
* [OLMIS-5601](https://openlmis.atlassian.net/browse/OLMIS-5601): Categorise physical inventory line item under program product category for PDF export
* [OLMIS-4583](https://openlmis.atlassian.net/browse/OLMIS-4583): Added valid source for Balaka District Warehouse

3.1.0 / 2018-08-16
==================

New functionality added in a backwards-compatible manner:
* [OLMIS-4599](https://openlmis.atlassian.net/browse/OLMIS-4599): Add ability to retrieve a stock card reason by id
* [OLMIS-4598](https://openlmis.atlassian.net/browse/OLMIS-4598): Add tags to StockCardLineItemReason
* [OLMIS-4597](https://openlmis.atlassian.net/browse/OLMIS-4597): Add an endpoint to retrieve all tags associated with reasons.
* [OLMIS-4622](https://openlmis.atlassian.net/browse/OLMIS-4622): Updated valid reason search endpoint to not require program and facility type and accept reason parameter.
* [OLMIS-4746](https://openlmis.atlassian.net/browse/OLMIS-4746): Added Stock Card Range Summaries endpoint.
* [OLMIS-4404](https://openlmis.atlassian.net/browse/OLMIS-4404): Added nonEmptyOnly flag to the v2 stockCardSummaries endpoint.

Improvements:
* [OLMIS-4648](https://openlmis.atlassian.net/browse/OLMIS-4648): Added Jenkinsfile
* [OLMIS-2923](https://openlmis.atlassian.net/browse/OLMIS-2923): Updated demo data loading approach
* [OLMIS-4717](https://openlmis.atlassian.net/browse/OLMIS-4717): Added default tags for bootstrap reasons.
* [OLMIS-4905](https://openlmis.atlassian.net/browse/OLMIS-4905): Updated notification service to use v2 endpoint.
* [OLMIS-4866](https://openlmis.atlassian.net/browse/OLMIS-4866): Added demo data for Stock Based Requisitions.

3.0.0 / 2018-04-24
==================

Contract breaking changes:
* [OLMIS-3295](https://openlmis.atlassian.net/browse/OLMIS-3295): Modified stock event structure
  * adjustments in each stock event line item contains only reasonId and quantity fields
* [OLMIS-3921](https://openlmis.atlassian.net/browse/OLMIS-3921): Removed validations from the Stock Management Physical Inventory API to allow reasons that do not account for the entire quantity. There may be a positive or negative unaccounted for quantity

New functionality:
* [OLMIS-4052](https://openlmis.atlassian.net/browse/OLMIS-4052): Added version 2 of stock card summaries endpoint that combines both regular and "no cards" endpoints.

Improvements:
* [OLMIS-3614](https://openlmis.atlassian.net/browse/OLMIS-3614): Added extraData field to Stock Card Summary.
* [OLMIS-3996](https://openlmis.atlassian.net/browse/OLMIS-3996): Added reasonType parameter to GET /validReasons endpoint.
* [OLMIS-4227](https://openlmis.atlassian.net/browse/OLMIS-4227): Added stock cards for Lurio in demo data.

Bug fixes, security and performance improvements, also backwards-compatible:

* [OLMIS-3533](https://openlmis.atlassian.net/browse/OLMIS-3533): Avoid creating duplicate stock cards for the same pair of orderable and lot
* [OLMIS-3485](https://openlmis.atlassian.net/browse/OLMIS-3485): Fixed jasper report for stock view and summaries
* [OLMIS-3135](https://openlmis.atlassian.net/browse/OLMIS-3135): Handle API Key requests.
  * For now all requests are blocked.
* [OLMIS-3874](https://openlmis.atlassian.net/browse/OLMIS-3874): When getting orderables for stock cards, do not use FTAPs, but all orderables, to avoid a NullPointerException.
* [OLMIS-3820](https://openlmis.atlassian.net/browse/OLMIS-3820): Add lot stock cards to Cuamba and Assumane in demo data.
* [OLMIS-3778](https://openlmis.atlassian.net/browse/OLMIS-3778): Fixed service checks the rights of a wrong user
* [OLMIS-4310](https://openlmis.atlassian.net/browse/OLMIS-4310): All valid reasons, sources and destinations can now be retrieved by any authenticated user.
* [OLMIS-4335](https://openlmis.atlassian.net/browse/OLMIS-4335): Split huge requests to other services into smaller chunks
* [OLMIS-4281](https://openlmis.atlassian.net/browse/OLMIS-4281): Updated Orderable service to use new reference data API

2.0.0 / 2017-11-09
==================

Contract breaking changes:

* [OLMIS-2732](https://openlmis.atlassian.net/browse/OLMIS-2732): Print submitted physical inventory
  * During work on this ticket physical inventory API was redesigned to be RESTful.

New functionality that are backwards-compatible
* [OLMIS-3246](https://openlmis.atlassian.net/browse/OLMIS-3246): Add column hidden to valid reasons
  * Default value is false.
  * Updated demo data so reason assignments for Consumed, Receipts, Beginning Balance Excess and Beginning Balance Insufficiency are hidden.

Bug fixes, security and performance improvements, also backwards-compatible:

* [OLMIS-3148](https://openlmis.atlassian.net/browse/OLMIS-3148): Added missing messages for error keys
* [OLMIS-3346](https://openlmis.atlassian.net/browse/OLMIS-3346): Increase performance of POST /stockEvents endpoint by reducing db calls and use lazy-loading in the stock event process context. Also changed logic for notification of stockout to asynchronous.

1.0.0 / 2017-09-01
==================

* Released openlmis-stockmanagement 1.0.0 as part of openlmis-ref-distro 3.2.0.
 * This was the first stable release of openlmis-stockmanagement.
