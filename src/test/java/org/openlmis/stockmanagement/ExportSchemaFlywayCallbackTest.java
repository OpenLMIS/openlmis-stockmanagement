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

package org.openlmis.stockmanagement;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import org.apache.commons.io.IOUtils;
import org.flywaydb.core.api.callback.Context;
import org.flywaydb.core.api.callback.Event;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ExportSchemaFlywayCallbackTest {

  private ExportSchemaFlywayCallback callback;

  private String startedCommand;

  @Mock
  private Context context;

  @Mock
  private Process proc;

  @Before
  public void setUp() throws IOException, InterruptedException {
    callback = new ExportSchemaFlywayCallback() {
      @Override
      Process start(String command) {
        startedCommand = command;
        return proc;
      }
    };
    InputStream stubStdOut = IOUtils.toInputStream("Out test line", "UTF-8");
    when(proc.getInputStream()).thenReturn(stubStdOut);
    when(proc.waitFor()).thenReturn(0);
  }

  @Test
  public void afterMigrateShouldProcessStreams() throws InterruptedException {
    callback.handle(Event.AFTER_MIGRATE, context);

    assertEquals("/app/export_schema.sh stockmanagement", startedCommand);
    verify(proc).waitFor();
  }
}
