package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.viewmodel.InvoiceViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `verify main activity launching succeeds`() {
    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    assertNotNull(controller.get())
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Invoice Calculator", appName)
  }

  @Test
  fun `verify auto-rate boundaries and taxable calculation`() {
    val viewModel = InvoiceViewModel()
    
    // Total 400 -> final amount below 500, so Low Tier 1.74%
    viewModel.onSoftwareTotalChange("400")
    var state = viewModel.uiState.value
    assertEquals(400.0, state.taxableAmount, 0.001)
    assertEquals(1.74, state.selectedRate, 0.001)

    // Total 600 -> final amount 585 (>= 500), so High Tier 2.6212%
    viewModel.onSoftwareTotalChange("600")
    state = viewModel.uiState.value
    assertEquals(2.6212, state.selectedRate, 0.001)
    assertEquals(585L, state.finalInvoiceTotal)

    // Set total software to 10000. Final amount well above 500
    // Rate should default to 2.6212
    viewModel.onSoftwareTotalChange("10000")
    state = viewModel.uiState.value
    assertEquals(10000.0, state.taxableAmount, 0.001)
    assertEquals(2.6212, state.selectedRate, 0.001)
  }

  @Test
  fun `verify complex calculations with dynamic bonus items`() {
    val viewModel = InvoiceViewModel()
    
    // Software total = 10,000
    viewModel.onSoftwareTotalChange("10000")
    
    // Add two bonuses: 1,500 and 2,500
    viewModel.addBonusRow()
    val firstBonus = viewModel.uiState.value.bonuses[0]
    viewModel.updateBonusRow(firstBonus.id, "1500")

    viewModel.addBonusRow()
    val secondBonus = viewModel.uiState.value.bonuses[1]
    viewModel.updateBonusRow(secondBonus.id, "2500")
    
    val state = viewModel.uiState.value
    // Total Bonuses should be 1500 + 2500 = 4000
    assertEquals(4000.0, state.totalBonus, 0.001)
    
    // Taxable Amount should be 10000 - 4000 = 6000
    assertEquals(6000.0, state.taxableAmount, 0.001)
    
    // Final amount is above 500 -> Rate auto-switches to 2.6212%
    assertEquals(2.6212, state.selectedRate, 0.001)
    
    // Denominator = 1 + (2.6212 / 100) = 1.026212
    // Net Base = Math.round(6000 / 1.026212) = 5847
    assertEquals(5847L, state.netBase)
    
    // Final Invoice Total = Net Base (5847) + Total Bonus (4000) = 9847
    assertEquals(9847L, state.finalInvoiceTotal)
  }

  @Test
  fun `verify manual rate override overrides threshold auto-rate selection`() {
    val viewModel = InvoiceViewModel()
    
    // total software = 8000, under 6000 -> wait, 8000 is over 6000, so auto-rate is 2.6212
    viewModel.onSoftwareTotalChange("8000")
    var state = viewModel.uiState.value
    assertEquals(2.6212, state.selectedRate, 0.001)
    
    // Manually force rate selection to 1.74% (override)
    viewModel.selectRate(1.74)
    state = viewModel.uiState.value
    assertEquals(1.74, state.selectedRate, 0.001)
    
    // Denominator = 1 + (1.74 / 100) = 1.0174
    // Net Base = Math.round(8000 / 1.0174) = 7863
    assertEquals(7863L, state.netBase)
  }

  @Test
  fun `verify doctor csv export works correctly`() {
    val doctors = listOf(
        com.example.data.database.Doctor(
            setupType = "Medicare",
            floor = "2",
            name = "Dr. Test Name",
            specialty = "Cardiology",
            regularProducts = "Drug A, Drug B",
            hasServiceAgreement = true,
            serviceValue = "1.5 Lac",
            serviceProducts = "Drug A"
        )
    )
    val csv = com.example.ui.viewmodel.DoctorCsvHelper.exportDoctorsToCsv(doctors)
    
    // Verify header and contents
    assertNotNull(csv)
    org.junit.Assert.assertTrue(csv.contains("Setup Type,Floor,Doctor Name,Specialty"))
    org.junit.Assert.assertTrue(csv.contains("Medicare"))
    org.junit.Assert.assertTrue(csv.contains("Dr. Test Name"))
    org.junit.Assert.assertTrue(csv.contains("\"Drug A, Drug B\"")) // Properly quoted
  }

  @Test
  fun `verify doctor csv import parses correctly`() {
    val csvContent = """
        Setup Type,Floor,Doctor Name,Specialty,Regular Products,Has Service Agreement,Service Value,Service Products
        Pranto,Fl 3,Dr. Imported Name,ENT,Test Regular,true,2 Lac,Test Service
    """.trimIndent()
    
    val parsed = com.example.ui.viewmodel.DoctorCsvHelper.parseDoctorsFromCsv(csvContent)
    assertEquals(1, parsed.size)
    
    val doctor = parsed.first()
    assertEquals("Pranto", doctor.setupType)
    assertEquals("Fl 3", doctor.floor)
    assertEquals("Dr. Imported Name", doctor.name)
    assertEquals("ENT", doctor.specialty)
    assertEquals("Test Regular", doctor.regularProducts)
    org.junit.Assert.assertTrue(doctor.hasServiceAgreement)
    assertEquals("2 Lac", doctor.serviceValue)
    assertEquals("Test Service", doctor.serviceProducts)
  }

  @Test
  fun `verify opsonin csv export generates valid format`() {
    val monthName = "January"
    val daysInMonth = 31
    val values = mapOf(
        1 to 1500.0,
        2 to null,
        3 to 2200.50
    )
    val csv = com.example.ui.viewmodel.OpsoninCsvHelper.exportToCsv(monthName, daysInMonth, values)
    
    // Verify file structure
    assertNotNull(csv)
    org.junit.Assert.assertTrue(csv.contains("OPSONIN LC,"))
    org.junit.Assert.assertTrue(csv.contains("Date,Taka"))
    org.junit.Assert.assertTrue(csv.contains("1,1500"))
    org.junit.Assert.assertTrue(csv.contains("2,"))
    org.junit.Assert.assertTrue(csv.contains("3,2200.5"))
    // Total sum = 1500 + 2200.5 = 3700.5
    org.junit.Assert.assertTrue(csv.contains("T,3700.5"))
  }

  @Test
  fun `verify opsonin csv import parses valid file`() {
    val csvContent = """
        OPSONIN LC,
        Date,Taka
        1,1500
        2,
        3,2200.75
        T,3700.75
    """.trimIndent()
    
    val parsed = com.example.ui.viewmodel.OpsoninCsvHelper.parseImportedCsv(csvContent)
    assertEquals(2, parsed.size)
    assertEquals(1500.0, parsed[1] ?: 0.0, 0.001)
    assertEquals(2200.75, parsed[3] ?: 0.0, 0.001)
    org.junit.Assert.assertNull(parsed[2])
  }
}
