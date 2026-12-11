package gov.irs.twe.factDictionary

import gov.irs.factgraph.types.Dollar
import gov.irs.factgraph.types.Enum
import gov.irs.factgraph.Path
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.prop.TableDrivenPropertyChecks

class CreditSpec extends AnyFunSuite with TableDrivenPropertyChecks {
  val factDictionary = setupFactDictionary()
  val single = Enum("single", "/filingStatusOptions")
  val mfs = Enum("marriedFilingSeparately", "/filingStatusOptions")
  val mfj = Enum("marriedFilingJointly", "/filingStatusOptions")
  val qss = Enum("qualifiedSurvivingSpouse", "/filingStatusOptions")
  val hoh = Enum("headOfHousehold", "/filingStatusOptions")

  test("ODC qualifying-relative help uses the 2026 gross-income threshold") {
    // Rev. Proc. 2025-32, section 4.23. This fact supplies help text;
    // the eligible-dependent count remains a user input.
    val graph = makeGraphWith(factDictionary)
    assert(graph.get("/odcDependentGrossIncomeThreshold").value.contains(Dollar("5300")))
  }

  test("test CTC: derives and phaseouts correctly") {
    val dataTable = Table(
      ("status", "agi", "ctcEligibleDependents", "expectedTotalCtc"),
      // Non-MFJ cases, max CTC is the lesser of total tentative tax and potential phase out

      (single, "20000", 0, "0"),
      (single, "20000", 1, "343"),
      (single, "20000", 2, "343"),
      (single, "20000", 3, "343"),
      (single, "20000", 4, "343"),
      (single, "50000", 0, "0"),
      (single, "50000", 1, "2300"),
      (single, "50000", 2, "3755"),
      (single, "50000", 3, "3755"),
      (single, "50000", 4, "3755"),
      (single, "70000", 0, "0"),
      (single, "70000", 1, "2300"),
      (single, "70000", 2, "4600"),
      (single, "70000", 3, "6295"),
      (single, "70000", 4, "6295"),
      (single, "70000", 5, "6295"),
      (single, "190000", 1, "2300"),
      (single, "200000", 1, "2300"),
      (single, "210000", 1, "1800"),
      (single, "220000", 1, "1300"),
      (single, "230000", 1, "800"),
      (single, "240000", 1, "300"),
      (single, "190000", 2, "4600"),
      (single, "200000", 2, "4600"),
      (single, "210000", 2, "4100"),
      (single, "220000", 2, "3600"),
      (single, "230000", 2, "3100"),
      (single, "240000", 2, "2600"),
      (mfj, "20000", 0, "0"),
      (mfj, "20000", 1, "0"),
      (mfj, "20000", 2, "0"),
      (mfj, "20000", 3, "0"),
      (mfj, "20000", 4, "0"),
      (mfj, "50000", 0, "0"),
      (mfj, "50000", 1, "1683"),
      (mfj, "50000", 2, "1683"),
      (mfj, "50000", 3, "1683"),
      (mfj, "50000", 4, "1683"),
      (mfj, "70000", 0, "0"),
      (mfj, "70000", 1, "2300"),
      (mfj, "70000", 2, "3907"),
      (mfj, "70000", 3, "3907"),
      (mfj, "70000", 4, "3907"),
      (mfj, "70000", 5, "3907"),
      (mfj, "390000", 1, "2300"),
      (mfj, "400000", 1, "2300"),
      (mfj, "410000", 1, "1800"),
      (mfj, "420000", 1, "1300"),
      (mfj, "430000", 1, "800"),
      (mfj, "440000", 1, "300"),
      (mfj, "390000", 2, "4600"),
      (mfj, "400000", 2, "4600"),
      (mfj, "410000", 2, "4100"),
      (mfj, "420000", 2, "3600"),
      (mfj, "430000", 2, "3100"),
      (mfj, "440000", 2, "2600"),
    )

    forAll(dataTable) { (status, agi, ctcEligibleDependents, expectedTotalCtc) =>
      val graph = makeGraphWith(
        factDictionary,
        Path("/filingStatus") -> status,
        Path("/agi") -> Dollar(agi),
        Path("/wantsStandardDeduction") -> true,
        Path("/ctcEligibleDependents") -> ctcEligibleDependents,
        Path("/treatFilersAsDependents") -> false,
        Path("/primaryFilerIsBlind") -> false,
        Path("/primaryFilerAge65OrOlder") -> false,
        Path("/secondaryFilerIsBlind") -> false,
        Path("/secondaryFilerAge65OrOlder") -> false,
        Path("/oB3Deductions") -> Dollar(0),
      )

      val actualCtc = graph.get("/totalCtc")
      assert(actualCtc.value.contains(Dollar(expectedTotalCtc)))
    }
  }

  test("test ODC: derives and phaseouts correctly") {
    val dataTable = Table(
      ("status", "agi", "odcEligibleDependents", "expectedTotalOdc"),
      // Non-MFJ cases, max ODC is the lesser of total potential ODC and potential phase out

      (single, "20000", 0, "0"),
      (single, "20000", 1, "343"),
      (single, "20000", 2, "343"),
      (single, "20000", 3, "343"),
      (single, "20000", 4, "343"),
      (single, "50000", 0, "0"),
      (single, "50000", 1, "500"),
      (single, "50000", 2, "1000"),
      (single, "50000", 3, "1500"),
      (single, "50000", 4, "2000"),
      (single, "70000", 0, "0"),
      (single, "70000", 1, "500"),
      (single, "70000", 2, "1000"),
      (single, "70000", 3, "1500"),
      (single, "70000", 4, "2000"),
      (single, "70000", 5, "2500"),
      (single, "190000", 1, "500"),
      (single, "200000", 1, "500"),
      (single, "210000", 1, "0"),
      (single, "220000", 1, "0"),
      (single, "230000", 1, "0"),
      (single, "240000", 1, "0"),
      (single, "190000", 2, "1000"),
      (single, "200000", 2, "1000"),
      (single, "210000", 2, "500"),
      (single, "220000", 2, "0"),
      (mfj, "20000", 0, "0"),
      (mfj, "20000", 1, "0"),
      (mfj, "20000", 2, "0"),
      (mfj, "20000", 3, "0"),
      (mfj, "20000", 4, "0"),
      (mfj, "50000", 0, "0"),
      (mfj, "50000", 1, "500"),
      (mfj, "50000", 2, "1000"),
      (mfj, "50000", 3, "1500"),
      (mfj, "50000", 4, "1683"),
      (mfj, "70000", 0, "0"),
      (mfj, "70000", 1, "500"),
      (mfj, "70000", 2, "1000"),
      (mfj, "70000", 3, "1500"),
      (mfj, "70000", 4, "2000"),
      (mfj, "70000", 5, "2500"),
      (mfj, "390000", 1, "500"),
      (mfj, "400000", 1, "500"),
      (mfj, "410000", 1, "0"),
      (mfj, "420000", 1, "0"),
      (mfj, "430000", 1, "0"),
      (mfj, "440000", 1, "0"),
      (mfj, "390000", 2, "1000"),
      (mfj, "400000", 2, "1000"),
      (mfj, "410000", 2, "500"),
      (mfj, "420000", 2, "0"),
    )

    forAll(dataTable) { (status, agi, odcEligibleDependents, expectedTotalOdc) =>
      val graph = makeGraphWith(
        factDictionary,
        Path("/filingStatus") -> status,
        Path("/agi") -> Dollar(agi),
        Path("/wantsStandardDeduction") -> true,
        Path("/odcEligibleDependents") -> odcEligibleDependents,
        Path("/treatFilersAsDependents") -> false,
        Path("/primaryFilerIsBlind") -> false,
        Path("/primaryFilerAge65OrOlder") -> false,
        Path("/secondaryFilerIsBlind") -> false,
        Path("/secondaryFilerAge65OrOlder") -> false,
        Path("/oB3Deductions") -> Dollar(0),
      )

      val actualOdc = graph.get("/totalOdc")
      assert(actualOdc.value.contains(Dollar(expectedTotalOdc)))

    }
  }

  test("test ACTC: derives and phaseouts correctly with no ODC dependents") {
    val dataTable = Table(
      (
        "status",
        "agi",
        "ctcEligibleDependents",
        "totalCtcAndOdc",
        "additionalCtc",
        "remainingCtcAndOdc",
        "totalPotentialActc",
      ),
      // Non-MFJ cases, max CTC is the lesser of total tentative tax and potential phase out

      (single, "20000", 0, "0", "0", "0", "0"),
      (single, "20000", 1, "343", "0", "1957", "1800"),
      (single, "20000", 2, "343", "0", "4257", "3600"),
      (single, "20000", 3, "343", "0", "6557", "5400"),
      (single, "20000", 4, "343", "0", "8857", "7200"),
      (single, "50000", 0, "0", "0", "0", "0"),
      (single, "50000", 1, "2300", "0", "0", "1800"),
      (single, "50000", 2, "3755", "0", "845", "3600"),
      (single, "50000", 3, "3755", "0", "3145", "5400"),
      (single, "50000", 4, "3755", "0", "5445", "7200"),
      (single, "70000", 0, "0", "0", "0", "0"),
      (single, "70000", 1, "2300", "0", "0", "1800"),
      (single, "70000", 2, "4600", "0", "0", "3600"),
      (single, "70000", 3, "6295", "0", "605", "5400"),
      (single, "70000", 4, "6295", "0", "2905", "7200"),
      (single, "70000", 5, "6295", "0", "5205", "9000"),
      (single, "190000", 1, "2300", "0", "0", "1800"),
      (single, "200000", 1, "2300", "0", "0", "1800"),
      (single, "210000", 1, "1800", "0", "0", "1800"),
      (single, "220000", 1, "1300", "0", "0", "1800"),
      (single, "230000", 1, "800", "0", "0", "1800"),
      (single, "240000", 1, "300", "0", "0", "1800"),
      (single, "190000", 2, "4600", "0", "0", "3600"),
      (single, "200000", 2, "4600", "0", "0", "3600"),
      (single, "210000", 2, "4100", "0", "0", "3600"),
      (single, "220000", 2, "3600", "0", "0", "3600"),
      (single, "230000", 2, "3100", "0", "0", "3600"),
      (single, "240000", 2, "2600", "0", "0", "3600"),
      (mfj, "20000", 0, "0", "0", "0", "0"),
      (mfj, "20000", 1, "0", "0", "2300", "1800"),
      (mfj, "20000", 2, "0", "0", "4600", "3600"),
      (mfj, "20000", 3, "0", "0", "6900", "5400"),
      (mfj, "20000", 4, "0", "0", "9200", "7200"),
      (mfj, "50000", 0, "0", "0", "0", "0"),
      (mfj, "50000", 1, "1683", "0", "617", "1800"),
      (mfj, "50000", 2, "1683", "0", "2917", "3600"),
      (mfj, "50000", 3, "1683", "0", "5217", "5400"),
      (mfj, "50000", 4, "1683", "0", "7517", "7200"),
      (mfj, "70000", 0, "0", "0", "0", "0"),
      (mfj, "70000", 1, "2300", "0", "0", "1800"),
      (mfj, "70000", 2, "3907", "0", "693", "3600"),
      (mfj, "70000", 3, "3907", "0", "2993", "5400"),
      (mfj, "70000", 4, "3907", "0", "5293", "7200"),
      (mfj, "70000", 5, "3907", "0", "7593", "9000"),
      (mfj, "390000", 1, "2300", "0", "0", "1800"),
      (mfj, "400000", 1, "2300", "0", "0", "1800"),
      (mfj, "410000", 1, "1800", "0", "0", "1800"),
      (mfj, "420000", 1, "1300", "0", "0", "1800"),
      (mfj, "430000", 1, "800", "0", "0", "1800"),
      (mfj, "440000", 1, "300", "0", "0", "1800"),
      (mfj, "390000", 2, "4600", "0", "0", "3600"),
      (mfj, "400000", 2, "4600", "0", "0", "3600"),
      (mfj, "410000", 2, "4100", "0", "0", "3600"),
      (mfj, "420000", 2, "3600", "0", "0", "3600"),
      (mfj, "430000", 2, "3100", "0", "0", "3600"),
      (mfj, "440000", 2, "2600", "0", "0", "3600"),
    )

    forAll(dataTable) {
      (status, agi, ctcEligibleDependents, totalCtcAndOdc, additionalCtc, remainingCtcAndOdc, totalPotentialActc) =>
        val graph = makeGraphWith(
          factDictionary,
          Path("/filingStatus") -> status,
          Path("/agi") -> Dollar(agi),
          Path("/wantsStandardDeduction") -> true,
          Path("/ctcEligibleDependents") -> ctcEligibleDependents,
          Path("/treatFilersAsDependents") -> false,
          Path("/primaryFilerIsBlind") -> false,
          Path("/primaryFilerAge65OrOlder") -> false,
          Path("/secondaryFilerIsBlind") -> false,
          Path("/secondaryFilerAge65OrOlder") -> false,
          Path("/oB3Deductions") -> Dollar(0),
        )

        val actualTotalCtcAndOdc = graph.get("/totalCtcAndOdc")
        val actualAdditionalCtc = graph.get("/additionalCtc")
        val actualRemainingCtcAndOdc = graph.get("/remainingCtcAndOdc")
        val actualTotalPotentialActc = graph.get("/totalPotentialActc")
        assert(actualTotalCtcAndOdc.value.contains(Dollar(totalCtcAndOdc)))
        assert(actualAdditionalCtc.value.contains(Dollar(additionalCtc)))
        assert(actualRemainingCtcAndOdc.value.contains(Dollar(remainingCtcAndOdc)))
        assert(actualTotalPotentialActc.value.contains(Dollar(totalPotentialActc)))
    }
  }

  test("test ACTC and total CDC/ODC: derives and phaseouts correctly with both CTC and ODC dependents") {
    val dataTable = Table(
      (
        "status",
        "agi",
        "ctcEligibleDependents",
        "odcEligibleDependents",
        "totalCtcAndOdc",
        "additionalCtc",
        "remainingCtcAndOdc",
        "totalPotentialActc",
      ),
      // Non-MFJ cases, max CTC is the lesser of total tentative tax and potential phase out

      (single, "20000", 0, 3, "343", "0", "1157", "0"),
      (single, "20000", 1, 3, "343", "0", "3457", "1800"),
      (single, "20000", 2, 1, "343", "0", "4757", "3600"),
      (single, "20000", 3, 0, "343", "0", "6557", "5400"),
      (single, "20000", 4, 0, "343", "0", "8857", "7200"),
      (single, "50000", 0, 0, "0", "0", "0", "0"),
      (single, "50000", 1, 1, "2800", "0", "0", "1800"),
      (single, "50000", 2, 0, "3755", "0", "845", "3600"),
      (single, "50000", 3, 2, "3755", "0", "4145", "5400"),
      (single, "50000", 4, 2, "3755", "0", "6445", "7200"),
      (single, "70000", 0, 0, "0", "0", "0", "0"),
      (single, "70000", 1, 0, "2300", "0", "0", "1800"),
      (single, "70000", 2, 1, "5100", "0", "0", "3600"),
      (single, "70000", 3, 1, "6295", "0", "1105", "5400"),
      (single, "70000", 4, 2, "6295", "0", "3905", "7200"),
      (single, "70000", 5, 3, "6295", "0", "6705", "9000"),
      (single, "190000", 1, 1, "2800", "0", "0", "1800"),
      (single, "200000", 1, 3, "3800", "0", "0", "1800"),
      (single, "210000", 1, 0, "1800", "0", "0", "1800"),
      (single, "220000", 1, 0, "1300", "0", "0", "1800"),
      (single, "230000", 1, 3, "2300", "0", "0", "1800"),
      (single, "240000", 1, 1, "800", "0", "0", "1800"),
      (single, "190000", 2, 1, "5100", "0", "0", "3600"),
      (single, "200000", 2, 2, "5600", "0", "0", "3600"),
      (single, "210000", 2, 0, "4100", "0", "0", "3600"),
      (single, "220000", 2, 2, "4600", "0", "0", "3600"),
      (single, "230000", 2, 2, "4100", "0", "0", "3600"),
      (single, "240000", 2, 1, "3100", "0", "0", "3600"),
      (mfj, "20000", 0, 2, "0", "0", "1000", "0"),
      (mfj, "20000", 1, 0, "0", "0", "2300", "1800"),
      (mfj, "20000", 2, 0, "0", "0", "4600", "3600"),
      (mfj, "20000", 3, 0, "0", "0", "6900", "5400"),
      (mfj, "20000", 4, 1, "0", "0", "9700", "7200"),
      (mfj, "50000", 0, 0, "0", "0", "0", "0"),
      (mfj, "50000", 1, 0, "1683", "0", "617", "1800"),
      (mfj, "50000", 2, 3, "1683", "0", "4417", "3600"),
      (mfj, "50000", 3, 2, "1683", "0", "6217", "5400"),
      (mfj, "50000", 4, 2, "1683", "0", "8517", "7200"),
      (mfj, "70000", 0, 2, "1000", "0", "0", "0"),
      (mfj, "70000", 1, 1, "2800", "0", "0", "1800"),
      (mfj, "70000", 2, 0, "3907", "0", "693", "3600"),
      (mfj, "70000", 3, 2, "3907", "0", "3993", "5400"),
      (mfj, "70000", 4, 3, "3907", "0", "6793", "7200"),
      (mfj, "70000", 5, 1, "3907", "0", "8093", "9000"),
      (mfj, "390000", 1, 3, "3800", "0", "0", "1800"),
      (mfj, "400000", 1, 2, "3300", "0", "0", "1800"),
      (mfj, "410000", 1, 2, "2800", "0", "0", "1800"),
      (mfj, "420000", 1, 1, "1800", "0", "0", "1800"),
      (mfj, "430000", 1, 0, "800", "0", "0", "1800"),
      (mfj, "440000", 1, 2, "1300", "0", "0", "1800"),
      (mfj, "390000", 2, 0, "4600", "0", "0", "3600"),
      (mfj, "400000", 2, 0, "4600", "0", "0", "3600"),
      (mfj, "410000", 2, 0, "4100", "0", "0", "3600"),
      (mfj, "420000", 2, 2, "4600", "0", "0", "3600"),
      (mfj, "430000", 2, 0, "3100", "0", "0", "3600"),
      (mfj, "440000", 2, 2, "3600", "0", "0", "3600"),
    )

    forAll(dataTable) {
      (
          status,
          agi,
          ctcEligibleDependents,
          odcEligibleDependents,
          totalCtcAndOdc,
          additionalCtc,
          remainingCtcAndOdc,
          totalPotentialActc,
      ) =>
        val graph = makeGraphWith(
          factDictionary,
          Path("/filingStatus") -> status,
          Path("/agi") -> Dollar(agi),
          Path("/wantsStandardDeduction") -> true,
          Path("/ctcEligibleDependents") -> ctcEligibleDependents,
          Path("/odcEligibleDependents") -> odcEligibleDependents,
          Path("/treatFilersAsDependents") -> false,
          Path("/primaryFilerIsBlind") -> false,
          Path("/primaryFilerAge65OrOlder") -> false,
          Path("/secondaryFilerIsBlind") -> false,
          Path("/secondaryFilerAge65OrOlder") -> false,
          Path("/oB3Deductions") -> Dollar(0),
        )

        val actualTotalCtcAndOdc = graph.get("/totalCtcAndOdc")
        val actualAdditionalCtc = graph.get("/additionalCtc")
        val actualRemainingCtcAndOdc = graph.get("/remainingCtcAndOdc")
        val actualTotalPotentialActc = graph.get("/totalPotentialActc")

        assert(actualTotalCtcAndOdc.value.contains(Dollar(totalCtcAndOdc)))
        assert(actualAdditionalCtc.value.contains(Dollar(additionalCtc)))
        assert(actualRemainingCtcAndOdc.value.contains(Dollar(remainingCtcAndOdc)))
        assert(actualTotalPotentialActc.value.contains(Dollar(totalPotentialActc)))
    }
  }
  test("test CDCC: derives and phaseouts correctly with varying AGI, qualifying persons and qualifying expenses") {
    val dataTable = Table(
      (
        "status",
        "cdccQualifyingPersons",
        "cdccQualifyingExpenses",
        "agi",
        "earnedIncomeSelf",
        "earnedIncomeSpouse",
        "expectedCdcc",
      ),
      (single, 1, "1500", "12000", "15000", "0", "0"),
      (single, 1, "4000", "12000", "15000", "0", "0"),
      (single, 2, "7000", "12000", "25000", "0", "0"),
      (single, 1, "3000", "16500", "25000", "0", "0"),
      (single, 2, "6000", "23500", "25000", "0", "693"),
      (single, 1, "3000", "30000", "35000", "0", "1260"),
      (single, 2, "6500", "42000", "55000", "0", "2160"),
      (single, 2, "5000", "45000", "50000", "0", "1750"),
      (single, 1, "3000", "45000", "52500", "0", "1050"),
      (single, 2, "1000", "45000", "50000", "0", "350"),
      (single, 3, "30000", "26000", "35000", "0", "943"),
      (single, 1, "1000", "35500", "40000", "0", "390"),
      (single, 1, "15000", "41500", "55000", "0", "1080"),
      (single, 3, "30000", "50000", "57000", "0", "2100"),
      (single, 1, "30000", "75000", "82900", "0", "1050"),
      (single, 3, "10000", "100000", "105000", "0", "1320"),
      (single, 1, "2000", "125000", "129000", "0", "400"),
      (single, 2, "30000", "150000", "160000", "0", "1200"),
      (single, 1, "30000", "175000", "185000", "0", "600"),
      (single, 2, "30000", "200000", "205000", "0", "1200"),
      (single, 1, "3000", "110000", "110000", "0", "600"),
      (single, 2, "6000", "250000", "200000", "0", "1200"),
      (mfs, 1, "1500", "12000", "15000", "0", "0"),
      (mfs, 1, "4000", "12000", "15000", "0", "0"),
      (mfs, 2, "7000", "12000", "25000", "0", "0"),
      (mfs, 1, "3000", "16500", "25000", "0", "0"),
      (mfs, 2, "6000", "23500", "25000", "0", "693"),
      (mfs, 1, "3000", "30000", "35000", "0", "1260"),
      (mfs, 2, "6500", "42000", "55000", "0", "2160"),
      (mfs, 2, "5000", "45000", "50000", "0", "1750"),
      (mfs, 1, "3000", "45000", "52500", "0", "1050"),
      (mfs, 2, "1000", "45000", "50000", "0", "350"),
      (mfs, 3, "30000", "26000", "35000", "0", "943"),
      (mfs, 1, "1000", "35500", "40000", "0", "390"),
      (mfs, 1, "15000", "41500", "55000", "0", "1080"),
      (mfs, 3, "30000", "50000", "57000", "0", "2100"),
      (mfs, 1, "30000", "75000", "82900", "0", "1050"),
      (mfs, 3, "10000", "100000", "105000", "0", "1320"),
      (mfs, 1, "2000", "125000", "129000", "0", "400"),
      (mfs, 2, "30000", "150000", "160000", "0", "1200"),
      (mfs, 1, "30000", "175000", "185000", "0", "600"),
      (mfs, 2, "30000", "200000", "205000", "0", "1200"),
      (mfj, 1, "1500", "12000", "15000", "20000", "0"),
      (mfj, 1, "4000", "12000", "15000", "10000", "0"),
      (mfj, 2, "7000", "12000", "25000", "0", "0"),
      (mfj, 1, "3000", "16500", "25000", "35000", "0"),
      (mfj, 2, "6000", "23500", "25000", "15000", "0"),
      (mfj, 1, "3000", "30000", "35000", "25000", "0"),
      (mfj, 2, "6500", "42000", "55000", "0", "0"),
      (mfj, 2, "5000", "45000", "50000", "60000", "1183"),
      (mfj, 1, "3000", "45000", "52500", "60000", "1050"),
      (mfj, 2, "1000", "45000", "50000", "60000", "350"),
      (mfj, 3, "30000", "26000", "35000", "60000", "0"),
      (mfj, 1, "1000", "35500", "40000", "60000", "231"),
      (mfj, 1, "15000", "41500", "55000", "60000", "833"),
      (mfj, 3, "30000", "50000", "57000", "60000", "1683"),
      (mfj, 1, "30000", "75000", "82900", "83000", "1050"),
      (mfj, 3, "10000", "100000", "105000", "0", "0"),
      (mfj, 1, "2000", "125000", "129000", "0", "0"),
      (mfj, 2, "30000", "150000", "160000", "160000", "2100"),
      (mfj, 1, "30000", "175000", "185000", "190000", "840"),
      (mfj, 2, "30000", "200000", "205000", "210000", "1320"),
      (mfj, 1, "3000", "215000", "150000", "150000", "600"),
      (mfj, 2, "10000", "400000", "250000", "250000", "1200"),
    )
    forAll(dataTable) {
      (
          status,
          cdccQualifyingPersons,
          cdccQualifyingExpenses,
          agi,
          earnedIncomeSelf,
          earnedIncomeSpouse,
          expectedCdcc,
      ) =>
        val graph = makeGraphWith(
          factDictionary,
          Path("/filingStatus") -> status,
          Path("/agi") -> Dollar(agi),
          Path("/wantsStandardDeduction") -> true,
          Path("/cdccQualifyingPersons") -> cdccQualifyingPersons,
          Path("/cdccQualifyingExpenses") -> Dollar(cdccQualifyingExpenses),
          Path("/earnedIncomeSelf") -> Dollar(earnedIncomeSelf),
          Path("/earnedIncomeSpouse") -> Dollar(earnedIncomeSpouse),
          Path("/treatFilersAsDependents") -> false,
          Path("/primaryFilerIsBlind") -> false,
          Path("/primaryFilerAge65OrOlder") -> false,
          Path("/secondaryFilerIsBlind") -> false,
          Path("/secondaryFilerAge65OrOlder") -> false,
          Path("/oB3Deductions") -> Dollar(0),
        )

        val actualCdcc = graph.get("/creditForChildAndDependentCareExpenses")
        assert(actualCdcc.value.contains(Dollar(expectedCdcc)))
    }
  }

  test("test education credit: $0 credit when filers are ineligible") {
    val dataTable = Table(
      (
        "status",
        "agi",
        "aotcQualifyingStudents",
        "aotcQualifiedEducationExpenses",
        "llcQualifiedEducationExpenses",
        "treatFilersAsDependents",
        "expectedAmericanOpportunityCredit",
        "expectedLifetimeLearningCredit",
      ),

      //      MFS is ineligible for either credit no matter the other inputs
      (mfs, "15000", 1, "4000", "7543.18", false, "0", "0"),
      (mfs, "20000", 1, "4000", "8456.7", false, "0", "0"),
      (mfs, "25000", 1, "4000", "22751.82", false, "0", "0"),
      (mfs, "40000", 1, "4000", "14803.12", false, "0", "0"),
      (mfs, "50000", 1, "4000", "20005.34", false, "0", "0"),
      (mfs, "60000", 1, "2000", "9089.8", false, "0", "0"),
      (mfs, "70000", 2, "4000", "23394.93", false, "0", "0"),
      (mfs, "75000", 0, "0", "2385.3", false, "0", "0"),
      (mfs, "79000", 1, "4000", "24544.87", false, "0", "0"),
      (mfs, "80000", 1, "4000", "23731.22", false, "0", "0"),
      (mfs, "82000", 1, "4000", "12102.55", false, "0", "0"),
      (mfs, "85000", 1, "4000", "20281.4", false, "0", "0"),
      (mfs, "88000", 1, "4000", "17619.49", false, "0", "0"),
      (mfs, "89000", 1, "4000", "4865.28", false, "0", "0"),
      (mfs, "90000", 1, "4000", "5123.66", false, "0", "0"),
      (mfs, "95000", 1, "4000", "17673.91", false, "0", "0"),
      (mfs, "45000", 1, "4000", "18918.72", false, "0", "0"),
      (mfs, "85000", 1, "4000", "3022.83", false, "0", "0"),
      (mfs, "110000", 2, "4000", "19558.02", false, "0", "0"),
      (mfs, "125000", 1, "4000", "23719.39", false, "0", "0"),

      //      if filers are dependents, they are ineligible for either credit no matter the other inputs
      (single, "15000", 1, "4000", "7543.18", true, "0", "0"),
      (single, "20000", 1, "4000", "8456.7", true, "0", "0"),
      (single, "25000", 1, "4000", "22751.82", true, "0", "0"),
      (single, "40000", 1, "4000", "14803.12", true, "0", "0"),
      (single, "50000", 1, "4000", "20005.34", true, "0", "0"),
      (single, "60000", 1, "2000", "9089.8", true, "0", "0"),
      (single, "70000", 2, "4000", "23394.93", true, "0", "0"),
      (single, "75000", 0, "0", "2385.3", true, "0", "0"),
      (single, "79000", 1, "4000", "24544.87", true, "0", "0"),
      (single, "80000", 1, "4000", "23731.22", true, "0", "0"),
      (mfj, "82000", 1, "4000", "12102.55", true, "0", "0"),
      (mfj, "85000", 1, "4000", "20281.4", true, "0", "0"),
      (mfj, "88000", 1, "4000", "17619.49", true, "0", "0"),
      (mfj, "89000", 1, "4000", "4865.28", true, "0", "0"),
      (mfj, "90000", 1, "4000", "5123.66", true, "0", "0"),
      (mfj, "95000", 1, "4000", "17673.91", true, "0", "0"),
      (mfj, "45000", 1, "4000", "18918.72", true, "0", "0"),
      (mfj, "85000", 1, "4000", "3022.83", true, "0", "0"),
      (mfj, "110000", 2, "4000", "19558.02", true, "0", "0"),
      (mfj, "125000", 1, "4000", "23719.39", true, "0", "0"),
    )
    forAll(dataTable) {
      (
          status,
          agi,
          aotcQualifyingStudents,
          aotcQualifiedEducationExpenses,
          llcQualifiedEducationExpenses,
          treatFilersAsDependents,
          expectedAmericanOpportunityCredit,
          expectedLifetimeLearningCredit,
      ) =>
        val graph = makeGraphWith(
          factDictionary,
          Path("/filingStatus") -> status,
          Path("/agi") -> Dollar(agi),
          Path("/qualifyingStudents") -> aotcQualifyingStudents,
          Path("/aotcQualifiedEducationExpenses") -> Dollar(aotcQualifiedEducationExpenses),
          Path("/llcQualifiedEducationExpenses") -> Dollar(llcQualifiedEducationExpenses),
          Path("/treatFilersAsDependents") -> treatFilersAsDependents,
          Path("/primaryFilerIsBlind") -> false,
          Path("/primaryFilerAge65OrOlder") -> false,
          Path("/secondaryFilerIsBlind") -> false,
          Path("/secondaryFilerAge65OrOlder") -> false,
          Path("/oB3Deductions") -> Dollar(0),
        )

        val americanOpportunityCredit = graph.get("/americanOpportunityCredit")
        val lifetimeLearningCredit = graph.get("/lifetimeLearningCredit")

        assert(americanOpportunityCredit.value.contains(Dollar(expectedAmericanOpportunityCredit)))
        assert(lifetimeLearningCredit.value.contains(Dollar(expectedLifetimeLearningCredit)))
    }
  }

  test("education credits: Form 8863 AOTC formula; LLC blocked for a single AOTC student") {
    val graph = makeGraphWith(
      factDictionary,
      Path("/filingStatus") -> mfj,
      Path("/agi") -> Dollar("104000"),
      Path("/qualifyingStudents") -> 1,
      Path("/aotcQualifiedEducationExpenses") -> Dollar("3000"),
      Path("/llcQualifiedEducationExpenses") -> Dollar("3000"),
      Path("/treatFilersAsDependents") -> false,
      Path("/primaryFilerIsBlind") -> false,
      Path("/primaryFilerAge65OrOlder") -> false,
      Path("/secondaryFilerIsBlind") -> false,
      Path("/secondaryFilerAge65OrOlder") -> false,
      Path("/oB3Deductions") -> Dollar(0),
    )

    assert(graph.get("/americanOpportunityCredit").value.contains(Dollar("900")))
    assert(graph.get("/lifetimeLearningCredit").value.contains(Dollar("0")))
    assert(graph.get("/aotcNonRefundablePortion").value.contains(Dollar("1350")))
  }

  test("test EITC: calculation and phase out are calculated correctly") {
    val dataTable = Table(
      (
        "status",
        "agi",
        "earnedIncomeSelf",
        "earnedIncomeSpouse",
        "eitcQualifyingChildren",
        "primaryFilerAge65OrOlder",
        "secondaryFilerAge65OrOlder",
        "treatFilersAsDependents",
        "nonTaxableInterestIncome",
        "interestExcludingNonTaxableIncome",
        "ordinaryDividendsIncome",
        "shortTermCapitalGainsIncome",
        "longTermCapitalGainsIncome",
        "expectedEitc",
      ),

      // non-MFJ should have the same results, as we aren't checking for filing status specific eligibility
      (single, "5000", "5000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "1709"),
      (single, "5000", "5000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "384"),
      (single, "6000", "6000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "2049"),
      (single, "7000", "7000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "2810"),
      (single, "9000", "9000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "685"),
      (single, "12000", "12000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "623"),
      (single, "15000", "15000", "0", 1, true, false, false, "0", "0", "0", "0", "0", "4573"),
      (single, "20000", "20000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "7552"),
      (single, "20000", "20000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "8496"),
      (single, "25100", "25000", "0", 1, false, false, false, "100", "0", "0", "0", "0", "4499"),
      (single, "30000", "30000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "3716"),
      (single, "35000", "35000", "0", 2, true, false, false, "0", "0", "0", "0", "0", "5369"),
      (single, "35000", "20000", "0", 0, false, false, false, "15000", "0", "0", "0", "0", "0"),
      (single, "36001", "25000", "0", 1, false, false, false, "11001", "0", "0", "0", "0", "2757"),
      (single, "40000", "40000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "5260"),
      (single, "56000", "56000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "947"),
      (single, "65000", "50000", "0", 1, false, false, false, "0", "15000", "0", "0", "0", "0"),
      (single, "75000", "75000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "0"),
      (single, "85000", "70000", "0", 0, false, false, false, "0", "7000", "4000", "4000", "0", "0"),
      (single, "90000", "75000", "0", 1, false, false, false, "0", "3000", "3000", "3000", "6000", "0"),
      (qss, "5000", "5000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "1709"),
      (qss, "5000", "5000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "384"),
      (qss, "6000", "6000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "2049"),
      (qss, "7000", "7000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "2810"),
      (qss, "9000", "9000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "685"),
      (qss, "12000", "12000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "623"),
      (qss, "15000", "15000", "0", 1, true, false, false, "0", "0", "0", "0", "0", "4573"),
      (qss, "20000", "20000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "7552"),
      (qss, "20000", "20000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "8496"),
      (qss, "25100", "25000", "0", 1, false, false, false, "100", "0", "0", "0", "0", "4499"),
      (qss, "30000", "30000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "3716"),
      (qss, "35000", "35000", "0", 2, true, false, false, "0", "0", "0", "0", "0", "5369"),
      (qss, "35000", "20000", "0", 0, false, false, false, "15000", "0", "0", "0", "0", "0"),
      (qss, "36001", "25000", "0", 1, false, false, false, "11001", "0", "0", "0", "0", "2757"),
      (qss, "40000", "40000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "5260"),
      (qss, "56000", "56000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "947"),
      (qss, "65000", "50000", "0", 1, false, false, false, "0", "15000", "0", "0", "0", "0"),
      (qss, "75000", "75000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "0"),
      (qss, "85000", "70000", "0", 0, false, false, false, "0", "7000", "4000", "4000", "0", "0"),
      (qss, "90000", "75000", "0", 1, false, false, false, "0", "3000", "3000", "3000", "6000", "0"),
      (mfs, "5000", "5000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "1709"),
      (mfs, "5000", "5000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "384"),
      (mfs, "6000", "6000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "2049"),
      (mfs, "7000", "7000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "2810"),
      (mfs, "9000", "9000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "685"),
      (mfs, "12000", "12000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "623"),
      (mfs, "15000", "15000", "0", 1, true, false, false, "0", "0", "0", "0", "0", "4573"),
      (mfs, "20000", "20000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "7552"),
      (mfs, "20000", "20000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "8496"),
      (mfs, "25100", "25000", "0", 1, false, false, false, "100", "0", "0", "0", "0", "4499"),
      (mfs, "30000", "30000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "3716"),
      (mfs, "35000", "35000", "0", 2, true, false, false, "0", "0", "0", "0", "0", "5369"),
      (mfs, "35000", "20000", "0", 0, false, false, false, "15000", "0", "0", "0", "0", "0"),
      (mfs, "36001", "25000", "0", 1, false, false, false, "11001", "0", "0", "0", "0", "2757"),
      (mfs, "40000", "40000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "5260"),
      (mfs, "56000", "56000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "947"),
      (mfs, "65000", "50000", "0", 1, false, false, false, "0", "15000", "0", "0", "0", "0"),
      (mfs, "75000", "75000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "0"),
      (mfs, "85000", "70000", "0", 0, false, false, false, "0", "7000", "4000", "4000", "0", "0"),
      (mfs, "90000", "75000", "0", 1, false, false, false, "0", "3000", "3000", "3000", "6000", "0"),
      (hoh, "5000", "5000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "1709"),
      (hoh, "5000", "5000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "384"),
      (hoh, "6000", "6000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "2049"),
      (hoh, "7000", "7000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "2810"),
      (hoh, "9000", "9000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "685"),
      (hoh, "12000", "12000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "623"),
      (hoh, "15000", "15000", "0", 1, true, false, false, "0", "0", "0", "0", "0", "4573"),
      (hoh, "20000", "20000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "7552"),
      (hoh, "20000", "20000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "8496"),
      (hoh, "25100", "25000", "0", 1, false, false, false, "100", "0", "0", "0", "0", "4499"),
      (hoh, "30000", "30000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "3716"),
      (hoh, "35000", "35000", "0", 2, true, false, false, "0", "0", "0", "0", "0", "5369"),
      (hoh, "35000", "20000", "0", 0, false, false, false, "15000", "0", "0", "0", "0", "0"),
      (hoh, "36001", "25000", "0", 1, false, false, false, "11001", "0", "0", "0", "0", "2757"),
      (hoh, "40000", "40000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "5260"),
      (hoh, "56000", "56000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "947"),
      (hoh, "65000", "50000", "0", 1, false, false, false, "0", "15000", "0", "0", "0", "0"),
      (hoh, "75000", "75000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "0"),
      (hoh, "85000", "70000", "0", 0, false, false, false, "0", "7000", "4000", "4000", "0", "0"),
      (hoh, "90000", "75000", "0", 1, false, false, false, "0", "3000", "3000", "3000", "6000", "0"),

      //      MFJ
      (mfj, "5000", "5000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "1709"),
      (mfj, "5000", "5000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "384"),
      (mfj, "6000", "6000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "2049"),
      (mfj, "7000", "7000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "2810"),
      (mfj, "9000", "9000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "685"),
      (mfj, "12000", "12000", "0", 0, false, false, false, "0", "0", "0", "0", "0", "685"),
      (mfj, "15000", "15000", "0", 1, true, false, false, "0", "0", "0", "0", "0", "4573"),
      (mfj, "20000", "20000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "7552"),
      (mfj, "20000", "20000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "8496"),
      (mfj, "25100", "25000", "0", 1, false, false, false, "100", "0", "0", "0", "0", "4573"),
      (mfj, "30000", "30000", "0", 1, false, false, false, "0", "0", "0", "0", "0", "4573"),
      (mfj, "35000", "35000", "0", 2, true, false, false, "0", "0", "0", "0", "0", "6951"),
      (mfj, "35000", "20000", "0", 0, false, false, false, "15000", "0", "0", "0", "0", "0"),
      (mfj, "36001", "25000", "0", 1, false, false, false, "11001", "0", "0", "0", "0", "3957"),
      (mfj, "40000", "40000", "0", 3, false, false, false, "0", "0", "0", "0", "0", "6842"),
      (mfj, "56000", "56000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "2528"),
      (mfj, "65000", "50000", "0", 1, false, false, false, "0", "15000", "0", "0", "0", "0"),
      (mfj, "75000", "75000", "0", 2, false, false, false, "0", "0", "0", "0", "0", "0"),
      (mfj, "85000", "70000", "0", 0, false, false, false, "0", "7000", "4000", "4000", "0", "0"),
      (mfj, "90000", "75000", "0", 1, false, false, false, "0", "3000", "3000", "3000", "6000", "0"),
    )
    forAll(dataTable) {
      (
          status,
          agi,
          earnedIncomeSelf,
          earnedIncomeSpouse,
          eitcQualifyingChildren,
          primaryFilerAge65OrOlder,
          secondaryFilerAge65OrOlder,
          treatFilersAsDependents,
          nonTaxableInterestIncome,
          interestExcludingNonTaxableIncome,
          ordinaryDividendsIncome,
          shortTermCapitalGainsIncome,
          longTermCapitalGainsIncome,
          expectedEitc,
      ) =>
        val graph = makeGraphWith(
          factDictionary,
          Path("/filingStatus") -> status,
          Path("/agi") -> Dollar(agi),
          Path("/earnedIncomeSelf") -> Dollar(earnedIncomeSelf),
          Path("/earnedIncomeSpouse") -> Dollar(earnedIncomeSpouse),
          Path("/eitcQualifyingChildren") -> eitcQualifyingChildren,
          Path("/primaryFilerAge65OrOlder") -> primaryFilerAge65OrOlder,
          Path("/secondaryFilerAge65OrOlder") -> secondaryFilerAge65OrOlder,
          Path("/treatFilersAsDependents") -> treatFilersAsDependents,
          Path("/taxExemptInterestIncome") -> Dollar(nonTaxableInterestIncome),
          Path("/taxableInterestIncome") -> Dollar(interestExcludingNonTaxableIncome),
          Path("/ordinaryDividendsIncome") -> Dollar(ordinaryDividendsIncome),
          Path("/shortTermCapitalGainsIncome") -> Dollar(shortTermCapitalGainsIncome),
          Path("/longTermCapitalGainsIncome") -> Dollar(longTermCapitalGainsIncome),
          Path("/primaryFilerIsBlind") -> false,
          Path("/secondaryFilerIsBlind") -> false,
          Path("/oB3Deductions") -> Dollar(0),
        )

        val actualEitc = graph.get("/earnedIncomeCredit")
        assert(actualEitc.value.contains(Dollar(expectedEitc)))
    }
  }

  test("test EITC: ineligible taxpayers do not receive EITC") {
    val dataTable = Table(
      (
        "status",
        "agi",
        "earnedIncomeSelf",
        "earnedIncomeSpouse",
        "eitcQualifyingChildren",
        "primaryFilerAge65OrOlder",
        "secondaryFilerAge65OrOlder",
        "treatFilersAsDependents",
        "primaryFilerAge25OrOlderForEitc",
        "secondaryFilerAge25OrOlderForEitc",
        "nonTaxableInterestIncome",
        "interestExcludingNonTaxableIncome",
        "ordinaryDividendsIncome",
        "shortTermCapitalGainsIncome",
        "longTermCapitalGainsIncome",
        "expectedEitc",
      ),
      //    single no QCs, self is dependent = no EITC
      (single, "5000", "5000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "5000", "5000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "6000", "6000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "7000", "7000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "9000", "9000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "12000", "12000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "15000", "15000", "0", 0, true, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "20000", "20000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "20000", "20000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "25100", "25000", "0", 0, false, false, true, true, true, "100", "0", "0", "0", "0", "0"),

      //    single no QCs, self is over 65 = no EITC
      (single, "30000", "30000", "0", 0, false, true, false, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "35000", "35000", "0", 0, false, true, false, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "35000", "20000", "0", 0, false, true, false, true, true, "15000", "0", "0", "0", "0", "0"),
      (single, "36001", "25000", "0", 0, false, true, false, true, true, "11001", "0", "0", "0", "0", "0"),
      (single, "40000", "40000", "0", 0, false, true, false, true, true, "0", "0", "0", "0", "0", "0"),
      (single, "56000", "56000", "0", 0, true, false, false, true, true, "0", "0", "0", "0", "0", "0"),

      //    single no QCs, self under 25 = no EITC
      (single, "30000", "30000", "0", 0, false, false, false, false, false, "0", "0", "0", "0", "0", "0"),
      (single, "35000", "35000", "0", 0, false, false, false, false, false, "0", "0", "0", "0", "0", "0"),
      (single, "35000", "20000", "0", 0, false, false, false, false, false, "15000", "0", "0", "0", "0", "0"),
      (single, "36001", "25000", "0", 0, false, false, false, false, false, "11001", "0", "0", "0", "0", "0"),
      (single, "40000", "40000", "0", 0, false, false, false, false, false, "0", "0", "0", "0", "0", "0"),
      (single, "56000", "56000", "0", 0, true, false, false, false, false, "0", "0", "0", "0", "0", "0"),

      //    MFJ no QCs, one or both filers are dependents = no EITC
      (mfj, "5000", "5000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "5000", "5000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "6000", "6000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "7000", "7000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "9000", "9000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "12000", "12000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "15000", "15000", "0", 0, true, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "20000", "20000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "20000", "20000", "0", 0, false, false, true, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "25100", "25000", "0", 0, false, false, true, true, true, "100", "0", "0", "0", "0", "0"),

      //    MFJ no QCs, self or spouse is over 65 = no EITC
      (mfj, "30000", "30000", "0", 0, false, true, false, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "35000", "35000", "0", 0, false, true, false, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "35000", "20000", "0", 0, false, true, false, true, true, "15000", "0", "0", "0", "0", "0"),
      (mfj, "36001", "25000", "0", 0, false, true, false, true, true, "11001", "0", "0", "0", "0", "0"),
      (mfj, "40000", "40000", "0", 0, false, true, false, true, true, "0", "0", "0", "0", "0", "0"),
      (mfj, "56000", "56000", "0", 0, true, false, false, true, true, "0", "0", "0", "0", "0", "0"),

      //    MFJ no QCs, self and spouse under 25 = no EITC
      (mfj, "30000", "30000", "0", 0, false, false, false, false, false, "0", "0", "0", "0", "0", "0"),
      (mfj, "35000", "35000", "0", 0, false, false, false, false, false, "0", "0", "0", "0", "0", "0"),
      (mfj, "35000", "20000", "0", 0, false, false, false, false, false, "15000", "0", "0", "0", "0", "0"),
      (mfj, "36001", "25000", "0", 0, false, false, false, false, false, "11001", "0", "0", "0", "0", "0"),
      (mfj, "40000", "40000", "0", 0, false, false, false, false, false, "0", "0", "0", "0", "0", "0"),
      (mfj, "56000", "56000", "0", 0, true, false, false, false, false, "0", "0", "0", "0", "0", "0"),
    )
    forAll(dataTable) {
      (
          status,
          agi,
          earnedIncomeSelf,
          earnedIncomeSpouse,
          eitcQualifyingChildren,
          primaryFilerAge65OrOlder,
          secondaryFilerAge65OrOlder,
          primaryFilerAge25OrOlderForEitc,
          secondaryFilerAge25OrOlderForEitc,
          treatFilersAsDependents,
          nonTaxableInterestIncome,
          interestExcludingNonTaxableIncome,
          ordinaryDividendsIncome,
          shortTermCapitalGainsIncome,
          longTermCapitalGainsIncome,
          expectedEitc,
      ) =>
        val graph = makeGraphWith(
          factDictionary,
          Path("/filingStatus") -> status,
          Path("/agi") -> Dollar(agi),
          Path("/earnedIncomeSelf") -> Dollar(earnedIncomeSelf),
          Path("/earnedIncomeSpouse") -> Dollar(earnedIncomeSpouse),
          Path("/eitcQualifyingChildren") -> eitcQualifyingChildren,
          Path("/primaryFilerAge65OrOlder") -> primaryFilerAge65OrOlder,
          Path("/secondaryFilerAge65OrOlder") -> secondaryFilerAge65OrOlder,
          Path("/primaryFilerAge25OrOlderForEitc") -> primaryFilerAge25OrOlderForEitc,
          Path("/secondaryFilerAge25OrOlderForEitc") -> secondaryFilerAge25OrOlderForEitc,
          Path("/treatFilersAsDependents") -> treatFilersAsDependents,
          Path("/taxExemptInterestIncome") -> Dollar(nonTaxableInterestIncome),
          Path("/taxableInterestIncome") -> Dollar(interestExcludingNonTaxableIncome),
          Path("/ordinaryDividendsIncome") -> Dollar(ordinaryDividendsIncome),
          Path("/shortTermCapitalGainsIncome") -> Dollar(shortTermCapitalGainsIncome),
          Path("/longTermCapitalGainsIncome") -> Dollar(longTermCapitalGainsIncome),
          Path("/primaryFilerIsBlind") -> false,
          Path("/secondaryFilerIsBlind") -> false,
          Path("/oB3Deductions") -> Dollar(0),
        )

        val actualEitc = graph.get("/earnedIncomeCredit")
        assert(actualEitc.value.contains(Dollar(expectedEitc)))
    }
  }

  test("test EITC: self-employment earned income is reduced by the SE tax deduction") {
    val graph = makeGraphWith(
      factDictionary,
      Path("/filingStatus") -> single,
      Path("/agi") -> Dollar("7435"),
      Path("/netSelfEmploymentIncomeSelf") -> Dollar("8000"),
      Path("/netSelfEmploymentIncomeSpouse") -> Dollar("0"),
      Path("/jobsIncomeSelf") -> Dollar("0"),
      Path("/jobsIncomeSpouse") -> Dollar("0"),
      Path("/eitcQualifyingChildren") -> 0,
      Path("/primaryFilerAge65OrOlder") -> false,
      Path("/secondaryFilerAge65OrOlder") -> false,
      Path("/treatFilersAsDependents") -> false,
      Path("/taxExemptInterestIncome") -> Dollar("0"),
      Path("/taxableInterestIncome") -> Dollar("0"),
      Path("/ordinaryDividendsIncome") -> Dollar("0"),
      Path("/shortTermCapitalGainsIncome") -> Dollar("0"),
      Path("/longTermCapitalGainsIncome") -> Dollar("0"),
      Path("/primaryFilerIsBlind") -> false,
      Path("/secondaryFilerIsBlind") -> false,
      Path("/oB3Deductions") -> Dollar(0),
    )

    assert(graph.get("/earnedIncomeTotal").value.contains(Dollar("7435")))
    assert(graph.get("/earnedIncomeCredit").value.contains(Dollar("568")))
  }
}
