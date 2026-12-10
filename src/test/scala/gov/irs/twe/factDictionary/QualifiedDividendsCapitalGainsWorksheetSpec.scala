package gov.irs.twe.factDictionary

import gov.irs.factgraph.types.Dollar
import gov.irs.factgraph.types.Enum
import gov.irs.factgraph.Path
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.prop.TableDrivenPropertyChecks

class QualifiedDividendsCapitalGainsWorksheetSpec extends AnyFunSuite with TableDrivenPropertyChecks {
  val factDictionary = setupFactDictionary()
  val single = Enum("single", "/filingStatusOptions")
  val mfj = Enum("marriedFilingJointly", "/filingStatusOptions")
  val qss = Enum("qualifiedSurvivingSpouse", "/filingStatusOptions")
  val hoh = Enum("headOfHousehold", "/filingStatusOptions")
  val mfs = Enum("marriedFilingSeparately", "/filingStatusOptions")
  // Set up shorthand for facts to check against our table data
  val filingStatus = Path("/filingStatus")
  val taxableIncome = Path("/taxableIncome")
  val qualifiedDividends = Path("/qualifiedDividendsIncome")
  val longTermCapitalGains = Path("/longTermCapitalGainsIncome")
  val amountAt0 = Path("/amountOfNetGainsTaxedAt0")
  val netGainTaxAmountWith15PercentTax = Path("/netGainTaxAmountWith15PercentTax")
  val netGainTaxAmountWith20PercentTax = Path("/netGainTaxAmountWith20PercentTax")
  val tentativeTaxFromTaxableIncome = Path("/tentativeTaxFromTaxableIncome")
  val tentativeTaxFromTaxableIncomeWithoutNetGains = Path("/tentativeTaxFromTaxableIncomeWithoutNetGains")
  val tentativeTaxFromTaxableIncomeWithNetCapitalGains = Path("/tentativeTaxFromTaxableIncomeWithNetCapitalGains")

  test("Calculates tentative tax with net capital gains for single, mfj, and hoh filers") {
    val dataTable = Table(
      ("status", "taxableIncome", "qualDiv", "ltCapitalGains", "amtAt0", "totalAt15", "totalAt20", "totalTax"),

      // Single tp with qualified dividends taxed at 0%
      (single, "40000", "4000", "1000", "5000", "0", "0", "3947.00"),
      // Single tp with qualified dividends, income at 0% threshhold
      (single, "48350", "5000", "0", "5000", "0", "0", "4949.00"),
      // Single tp with qualified dividends taxed at 0% and 15%
      (single, "53000", "5000", "3000", "6050", "292.5", "0", "5439.50"),
      // Single tp with qualified dividends, income at 15% threshhold
      (single, "533400", "15000", "0", "0", "2250", "0", "151447.00"),
      // Single tp with qualified dividends taxed at 15%
      (single, "87000", "10000", "2000", "0", "1800", "0", "12847.00"),
      // Single tp with qualified dividends taxed at 15% and 20%
      (single, "540000", "14000", "1000", "0", "2250", "0", "153757.00"),
      // Single tp with qualified dividends taxed at 20%,
      (single, "625000", "20000", "5000", "0", "0", "5000", "182757.00"),
      // MFS tp with qualified dividends taxed at 0%
      (mfs, "45000", "5000", "0", "5000", "0", "0", "4547.00"),
      // MFS tp with qualified dividends, income at 0% threshhold
      (mfs, "48350", "5000", "0", "5000", "0", "0", "4949.00"),
      // MFS tp with qualified dividends taxed at 0% and 15%
      (mfs, "53000", "5000", "3000", "6050", "292.5", "0", "5439.50"),
      // MFS tp with qualified dividends taxed at 15%
      (mfs, "87000", "10000", "2000", "0", "1800", "0", "12847.00"),
      // MFS tp with qualified dividends, income at 15% threshhold
      (mfs, "300000", "15000", "0", "0", "2250", "0", "69757.00"),
      // MFS tp with qualified dividends taxed at 15% and 20%
      (mfs, "307500", "14000", "1000", "0", "2250.0", "0", "72382.00"),
      // MFS tp with qualified dividends taxed at 20%,
      (mfs, "400000", "20000", "5000", "0", "0", "5000", "104007.00"),
      // MFJ tp with qualified dividends taxed at 0%
      (mfj, "90000", "3000", "7000", "10000", "0", "0", "9091.00"),
      // MFS tp with qualified dividends, income at 0% threshhold
      (mfj, "96700", "10000", "0", "10000", "0", "0", "9895.00"),
      // MFJ tp with qualified dividends taxed at 0% and 15%
      (mfj, "105000", "14500", "500", "12100", "435", "0", "10726.00"),
      // MFJ tp with qualified dividends taxed at 15%
      (mfj, "170000", "19000", "1000", "0", "3000", "0", "25083.00"),
      // MFJ tp with qualified dividends, income at 15% threshold
      (mfj, "600050", "25000", "0", "0", "3750", "0", "140531.00"),
      // MFJ tp with qualified dividends taxed at 15% and 20%
      (mfj, "615000", "15000", "10000", "0", "3750", "0", "145763.00"),
      // MFJ tp with qualified dividends taxed at 20%
      (mfj, "785000", "15000", "20000", "0", "0", "7000", "205013.00"),
      // QSS tp with qualified dividends taxed at 0%
      (qss, "90000", "3000", "7000", "10000", "0", "0", "9091.00"),
      // QSS tp with qualified dividends taxed at 0% and 15%
      (qss, "105000", "14500", "500", "12100", "435", "0", "10726.00"),
      // QSS tp with qualified dividends taxed at 15%
      (qss, "170000", "19000", "1000", "0", "3000", "0", "25083.00"),
      // QSS tp with qualified dividends taxed at 15% and 20%
      (qss, "615000", "15000", "10000", "0", "3750", "0", "145763.00"),
      // QSS tp with qualified dividends taxed at 20%
      (qss, "785000", "15000", "20000", "0", "0", "7000", "205013.00"),
      // HoH tp with qualified dividends taxed at 0%
      (hoh, "62000", "2000", "5000", "7000", "0", "0", "6238.00"),
      // HoH tp with qualified dividends, income at 0% threshold
      (hoh, "64750", "2000", "5000", "7000", "0", "0", "6568.00"),
      // HoH tp with qualified dividends taxed at 0% and 15%
      (hoh, "70000", "10000", "0", "8350", "247.50", "0", "7085.50"),
      // HoH tp with qualified dividends taxed at 15%
      (hoh, "115000", "15000", "0", "0", "2250", "0", "16920.00"),
      // HoH tp with qualified dividends, income at 15% threshold
      (hoh, "566700", "15000", "0", "0", "2250", "0", "161233.00"),
      // HoH tp with qualified dividends taxed at 15% and 20%
      (hoh, "580000", "10000", "10000", "0", "3000", "0", "164888.00"),
      // HoH tp with qualified dividends taxed at 20%
      (hoh, "680000", "30000", "0", "0", "0", "6000", "199388.00"),
    )
    forAll(dataTable) { (status, income, qDiv, ltGains, totalAt0, taxDueAt15, taxDueAt20, totalTax) =>
      //  Pass in necessary overrides to calculate qualified dividends withholding.
      val graph = makeGraphWith(
        factDictionary,
        filingStatus -> status,
        taxableIncome -> Dollar(income),
        qualifiedDividends -> Dollar(qDiv),
        longTermCapitalGains -> Dollar(ltGains),
      )

      // Get calculated values based on test data
      val taxTotal = graph.get(tentativeTaxFromTaxableIncomeWithNetCapitalGains)
      val amountTaxedAt0 = graph.get(amountAt0)
      val taxTotal15 = graph.get(netGainTaxAmountWith15PercentTax)
      val taxTotal20 = graph.get(netGainTaxAmountWith20PercentTax)

      assert(amountTaxedAt0.value.contains(Dollar(totalAt0)))
      assert(taxTotal15.value.contains(Dollar(taxDueAt15)))
      assert(taxTotal20.value.contains(Dollar(taxDueAt20)))
      assert(taxTotal.value.contains(Dollar(totalTax)))
    }
  }

  test("Tentative tax calculation always exclude net capital gain for single, mfj, and hoh filers with QDCG") {
    val dataTable = Table(
      ("status", "taxableIncome", "qualDiv", "ltCapitalGains", "amtAt0", "totalAt15", "totalAt20", "totalTax"),

      // Single tp with qualified dividends taxed at 0%
      (single, "40000", "4000", "1000", "5000", "0", "0", "3947.00"),
      // Single tp with qualified dividends, income at 0% threshhold
      (single, "48350", "5000", "0", "5000", "0", "0", "4949.00"),
      // Single tp with qualified dividends taxed at 0% and 15%
      (single, "53000", "5000", "3000", "6050", "292.5", "0", "5439.50"),
      // Single tp with qualified dividends, income at 15% threshhold
      (single, "533400", "15000", "0", "0", "2250", "0", "151447.00"),
      // Single tp with qualified dividends taxed at 15%
      (single, "87000", "10000", "2000", "0", "1800", "0", "12847.00"),
      // Single tp with qualified dividends taxed at 15% and 20%
      (single, "540000", "14000", "1000", "0", "2250", "0", "153757.00"),
      // Single tp with qualified dividends taxed at 20%,
      (single, "625000", "20000", "5000", "0", "0", "5000", "182757.00"),
      // MFS tp with qualified dividends taxed at 0%
      (mfs, "45000", "5000", "0", "5000", "0", "0", "4547.00"),
      // MFS tp with qualified dividends, income at 0% threshhold
      (mfs, "48350", "5000", "0", "5000", "0", "0", "4949.00"),
      // MFS tp with qualified dividends taxed at 0% and 15%
      (mfs, "53000", "5000", "3000", "6050", "292.5", "0", "5439.50"),
      // MFS tp with qualified dividends taxed at 15%
      (mfs, "87000", "10000", "2000", "0", "1800", "0", "12847.00"),
      // MFS tp with qualified dividends, income at 15% threshhold
      (mfs, "300000", "15000", "0", "0", "2250", "0", "69757.00"),
      // MFS tp with qualified dividends taxed at 15% and 20%
      (mfs, "307500", "14000", "1000", "0", "2250.0", "0", "72382.00"),
      // MFS tp with qualified dividends taxed at 20%,
      (mfs, "400000", "20000", "5000", "0", "0", "5000", "104007.00"),
      // MFJ tp with qualified dividends taxed at 0%
      (mfj, "90000", "3000", "7000", "10000", "0", "0", "9091.00"),
      // MFS tp with qualified dividends, income at 0% threshhold
      (mfj, "96700", "10000", "0", "10000", "0", "0", "9895.00"),
      // MFJ tp with qualified dividends taxed at 0% and 15%
      (mfj, "105000", "14500", "500", "12100", "435", "0", "10726.00"),
      // MFJ tp with qualified dividends taxed at 15%
      (mfj, "170000", "19000", "1000", "0", "3000", "0", "25083.00"),
      // MFJ tp with qualified dividends, income at 15% threshold
      (mfj, "600050", "25000", "0", "0", "3750", "0", "140531.00"),
      // MFJ tp with qualified dividends taxed at 15% and 20%
      (mfj, "615000", "15000", "10000", "0", "3750", "0", "145763.00"),
      // MFJ tp with qualified dividends taxed at 20%
      (mfj, "785000", "15000", "20000", "0", "0", "7000", "205013.00"),
      // QSS tp with qualified dividends taxed at 0%
      (qss, "90000", "3000", "7000", "10000", "0", "0", "9091.00"),
      // QSS tp with qualified dividends taxed at 0% and 15%
      (qss, "105000", "14500", "500", "12100", "435", "0", "10726.00"),
      // QSS tp with qualified dividends taxed at 15%
      (qss, "170000", "19000", "1000", "0", "3000", "0", "25083.00"),
      // QSS tp with qualified dividends taxed at 15% and 20%
      (qss, "615000", "15000", "10000", "0", "3750", "0", "145763.00"),
      // QSS tp with qualified dividends taxed at 20%
      (qss, "785000", "15000", "20000", "0", "0", "7000", "205013.00"),
      // HoH tp with qualified dividends taxed at 0%
      (hoh, "62000", "2000", "5000", "7000", "0", "0", "6238.00"),
      // HoH tp with qualified dividends, income at 0% threshold
      (hoh, "64750", "2000", "5000", "7000", "0", "0", "6568.00"),
      // HoH tp with qualified dividends taxed at 0% and 15%
      (hoh, "70000", "10000", "0", "8350", "247.50", "0", "7085.50"),
      // HoH tp with qualified dividends taxed at 15%
      (hoh, "115000", "15000", "0", "0", "2250", "0", "16920.00"),
      // HoH tp with qualified dividends, income at 15% threshold
      (hoh, "566700", "15000", "0", "0", "2250", "0", "161233.00"),
      // HoH tp with qualified dividends taxed at 15% and 20%
      (hoh, "580000", "10000", "10000", "0", "3000", "0", "164888.00"),
      // HoH tp with qualified dividends taxed at 20%
      (hoh, "680000", "30000", "0", "0", "0", "6000", "199388.00"),
    )
    forAll(dataTable) { (status, income, qDiv, ltGains, totalAt0, taxDueAt15, taxDueAt20, totalTax) =>
      //  Pass in necessary overrides to calculate qualified dividends withholding.
      val graph = makeGraphWith(
        factDictionary,
        filingStatus -> status,
        taxableIncome -> Dollar(income),
        qualifiedDividends -> Dollar(qDiv),
        longTermCapitalGains -> Dollar(ltGains),
      )

      // Get calculated values based on test data
      val amountTaxedAt0 = graph.get(amountAt0)
      val taxTotal15 = graph.get(netGainTaxAmountWith15PercentTax)
      val taxTotal20 = graph.get(netGainTaxAmountWith20PercentTax)
      val tentativeTax = graph.get(tentativeTaxFromTaxableIncome)
      val taxWithoutNetGains = graph.get(tentativeTaxFromTaxableIncomeWithoutNetGains)
      val taxWithNetGains = graph.get(tentativeTaxFromTaxableIncomeWithNetCapitalGains)

      assert(amountTaxedAt0.value.contains(Dollar(totalAt0)))
      assert(taxTotal15.value.contains(Dollar(taxDueAt15)))
      assert(taxTotal20.value.contains(Dollar(taxDueAt20)))
      assert(taxWithNetGains.value.contains(Dollar(totalTax)))
      assert(tentativeTax.value.contains(taxWithNetGains.value.get))
      assert(tentativeTax.value.get != taxWithoutNetGains.value.get)
      assert(taxWithNetGains.value.get != taxWithoutNetGains.value.get)
    }
  }

  test("Tentative tax calculation always include net capital loss for single, mfj, and hoh filers with QDCG") {
    val dataTable = Table(
      ("status", "taxableIncome", "qualDiv", "ltCapitalGains", "amtAt0", "totalAt15", "totalAt20", "totalTax"),

      // Single tp with qualified dividends taxed at 0%
      (single, "40000", "4000", "-50000", "4000.00", "0.00", "0.00", "4067.00"),
      // Single tp with qualified dividends, income at 0% threshhold
      (single, "48350", "5000", "-50000", "5000.00", "0.00", "0.00", "4949.00"),
      // Single tp with qualified dividends taxed at 0% and 15%
      (single, "53000", "5000", "-50000", "3050.00", "292.50", "0.00", "5799.50"),
      // Single tp with qualified dividends, income at 15% threshhold
      (single, "533400", "15000", "-50000", "0.00", "2250.00", "0.00", "151447.00"),
      // Single tp with qualified dividends taxed at 15%
      (single, "87000", "10000", "-50000", "0.00", "1500.00", "0.00", "12987.00"),
      // Single tp with qualified dividends taxed at 15% and 20%
      (single, "540000", "14000", "-50000", "0.00", "2100.00", "0.00", "153957.00"),
      // Single tp with qualified dividends taxed at 20%,
      (single, "625000", "20000", "-50000", "0.00", "0.00", "4000.00", "183507.00"),
      // MFS tp with qualified dividends taxed at 0%
      (mfs, "45000", "5000", "-50000", "5000.00", "0.00", "0.00", "4547.00"),
      // MFS tp with qualified dividends, income at 0% threshhold
      (mfs, "48350", "5000", "-50000", "5000.00", "0.00", "0.00", "4949.00"),
      // MFS tp with qualified dividends taxed at 0% and 15%
      (mfs, "53000", "5000", "-50000", "3050.00", "292.50", "0.00", "5799.50"),
      // MFS tp with qualified dividends taxed at 15%
      (mfs, "87000", "10000", "-50000", "0.00", "1500.00", "0.00", "12987.00"),
      // MFS tp with qualified dividends, income at 15% threshhold
      (mfs, "300000", "15000", "-50000", "0.00", "2250.00", "0.00", "69757.00"),
      // MFS tp with qualified dividends taxed at 15% and 20%
      (mfs, "307500", "14000", "-50000", "0.00", "2100.00", "0.00", "72582.00"),
      // MFS tp with qualified dividends taxed at 20%,
      (mfs, "400000", "20000", "-50000", "0.00", "0.00", "4000.00", "104757.00"),
      // MFJ tp with qualified dividends taxed at 0%
      (mfj, "90000", "3000", "-50000", "3000.00", "0.00", "0.00", "9931.00"),
      // MFS tp with qualified dividends, income at 0% threshhold
      (mfj, "96700", "10000", "-50000", "10000.00", "0.00", "0.00", "9895.00"),
      // MFJ tp with qualified dividends taxed at 0% and 15%
      (mfj, "105000", "14500", "-50000", "11600.00", "435.00", "0.00", "10786.00"),
      // MFJ tp with qualified dividends taxed at 15%
      (mfj, "170000", "19000", "-50000", "0.00", "2850.00", "0.00", "25153.00"),
      // MFJ tp with qualified dividends, income at 15% threshold
      (mfj, "600050", "25000", "-50000", "0.00", "3750.00", "0.00", "140531.00"),
      // MFJ tp with qualified dividends taxed at 15% and 20%
      (mfj, "615000", "15000", "-50000", "0.00", "2250.00", "0.00", "147763.00"),
      // MFJ tp with qualified dividends taxed at 20%
      (mfj, "785000", "15000", "-50000", "0.00", "0.00", "3000.00", "208013.00"),
      // QSS tp with qualified dividends taxed at 0%
      (qss, "90000", "3000", "-50000", "3000.00", "0.00", "0.00", "9931.00"),
      // QSS tp with qualified dividends taxed at 0% and 15%
      (qss, "105000", "14500", "-50000", "11600.00", "435.00", "0.00", "10786.00"),
      // QSS tp with qualified dividends taxed at 15%
      (qss, "170000", "19000", "-50000", "0.00", "2850.00", "0.00", "25153.00"),
      // QSS tp with qualified dividends taxed at 15% and 20%
      (qss, "615000", "15000", "-50000", "0.00", "2250.00", "0.00", "147763.00"),
      // QSS tp with qualified dividends taxed at 20%
      (qss, "785000", "15000", "-50000", "0.00", "0.00", "3000.00", "208013.00"),
      // HoH tp with qualified dividends taxed at 0%
      (hoh, "62000", "2000", "-50000", "2000.00", "0.00", "0.00", "6838.00"),
      // HoH tp with qualified dividends, income at 0% threshold
      (hoh, "64750", "2000", "-50000", "2000.00", "0.00", "0.00", "7168.00"),
      // HoH tp with qualified dividends taxed at 0% and 15%
      (hoh, "70000", "10000", "-50000", "8350.00", "247.50", "0.00", "7085.50"),
      // HoH tp with qualified dividends taxed at 15%
      (hoh, "115000", "15000", "-50000", "0.00", "2250.00", "0.00", "16920.00"),
      // HoH tp with qualified dividends, income at 15% threshold
      (hoh, "566700", "15000", "-50000", "0.00", "2250.00", "0.00", "161233.00"),
      // HoH tp with qualified dividends taxed at 15% and 20%
      (hoh, "580000", "10000", "-50000", "0.00", "1500.00", "0.00", "166888.00"),
      // HoH tp with qualified dividends taxed at 20%
      (hoh, "680000", "30000", "-50000", "0.00", "0.00", "6000.00", "199388.00"),
    )
    forAll(dataTable) { (status, income, qDiv, ltGains, totalAt0, taxDueAt15, taxDueAt20, totalTax) =>
      //  Pass in necessary overrides to calculate qualified dividends withholding.
      val graph = makeGraphWith(
        factDictionary,
        filingStatus -> status,
        taxableIncome -> Dollar(income),
        qualifiedDividends -> Dollar(qDiv),
        longTermCapitalGains -> Dollar(ltGains),
      )

      // Get calculated values based on test data
      val amountTaxedAt0 = graph.get(amountAt0)
      val taxTotal15 = graph.get(netGainTaxAmountWith15PercentTax)
      val taxTotal20 = graph.get(netGainTaxAmountWith20PercentTax)
      val tentativeTax = graph.get(tentativeTaxFromTaxableIncome)
      val taxWithoutNetGains = graph.get(tentativeTaxFromTaxableIncomeWithoutNetGains)
      val taxWithNetGains = graph.get(tentativeTaxFromTaxableIncomeWithNetCapitalGains)

      assert(amountTaxedAt0.value.contains(Dollar(totalAt0)))
      assert(taxTotal15.value.contains(Dollar(taxDueAt15)))
      assert(taxTotal20.value.contains(Dollar(taxDueAt20)))
      assert(taxWithNetGains.value.contains(Dollar(totalTax)))
      assert(tentativeTax.value.contains(taxWithNetGains.value.get))
    }
  }
  test("Calculates appropriate tax withholding for single, mfj, and hoh filers without QDCG") {
    val dataTable = Table(
      ("status", "taxableIncome", "qualDiv", "ltCapitalGains", "amtAt0", "totalAt15", "totalAt20", "totalTax"),
      (single, "40000", "0", "0", "0", "0", "0", "4547.00"),
      (single, "48350", "0", "0", "0", "0", "0", "5549.00"),
      (single, "53000", "0", "0", "0", "0", "0", "6207.00"),
      (single, "533400", "0", "0", "0", "0", "0", "154447.00"),
      (single, "87000", "0", "0", "0", "0", "0", "13687.00"),
      (single, "540000", "0", "0", "0", "0", "0", "156757.00"),
      (single, "625000", "0", "0", "0", "0", "0", "186507.00"),
      (mfs, "45000", "0", "0", "0", "0", "0", "5147.00"),
      (mfs, "48350", "0", "0", "0", "0", "0", "5549.00"),
      (mfs, "53000", "0", "0", "0", "0", "0", "6207.00"),
      (mfs, "87000", "0", "0", "0", "0", "0", "13687.00"),
      (mfs, "300000", "0", "0", "0", "0", "0", "72757.00"),
      (mfs, "307500", "0", "0", "0", "0", "0", "75382.00"),
      (mfs, "400000", "0", "0", "0", "0", "0", "107820.00"),
      (mfj, "90000", "0", "0", "0", "0", "0", "10291.00"),
      (mfj, "96700", "0", "0", "0", "0", "0", "11095.00"),
      (mfj, "105000", "0", "0", "0", "0", "0", "12183.00"),
      (mfj, "170000", "0", "0", "0", "0", "0", "26483.00"),
      (mfj, "600050", "0", "0", "0", "0", "0", "145531.00"),
      (mfj, "615000", "0", "0", "0", "0", "0", "150763.00"),
      (mfj, "785000", "0", "0", "0", "0", "0", "210263.00"),
      (qss, "90000", "0", "0", "0", "0", "0", "10291.00"),
      (qss, "105000", "0", "0", "0", "0", "0", "12183.00"),
      (qss, "170000", "0", "0", "0", "0", "0", "26483.00"),
      (qss, "615000", "0", "0", "0", "0", "0", "150763.00"),
      (qss, "785000", "0", "0", "0", "0", "0", "210263.00"),
      (hoh, "62000", "0", "0", "0", "0", "0", "7078.00"),
      (hoh, "64750", "0", "0", "0", "0", "0", "7408.00"),
      (hoh, "70000", "0", "0", "0", "0", "0", "8076.00"),
      (hoh, "115000", "0", "0", "0", "0", "0", "18088.00"),
      (hoh, "566700", "0", "0", "0", "0", "0", "164233.00"),
      (hoh, "580000", "0", "0", "0", "0", "0", "168888.00"),
      (hoh, "680000", "0", "0", "0", "0", "0", "204261.00"),
    )
    forAll(dataTable) { (status, income, qDiv, ltGains, totalAt0, taxDueAt15, taxDueAt20, totalTax) =>
      //  Pass in necessary overrides to calculate qualified dividends withholding.
      val graph = makeGraphWith(
        factDictionary,
        filingStatus -> status,
        taxableIncome -> Dollar(income),
        qualifiedDividends -> Dollar(qDiv),
        longTermCapitalGains -> Dollar(ltGains),
      )

      // Get calculated values based on test data
      val tentativeTax = graph.get(tentativeTaxFromTaxableIncome)
      val taxWithoutNetGains = graph.get(tentativeTaxFromTaxableIncomeWithoutNetGains)
      val taxWithNetGains = graph.get(tentativeTaxFromTaxableIncomeWithNetCapitalGains)
      val amountTaxedAt0 = graph.get(amountAt0)
      val taxTotal15 = graph.get(netGainTaxAmountWith15PercentTax)
      val taxTotal20 = graph.get(netGainTaxAmountWith20PercentTax)

      assert(amountTaxedAt0.value.contains(Dollar(totalAt0)))
      assert(taxTotal15.value.contains(Dollar(taxDueAt15)))
      assert(taxTotal20.value.contains(Dollar(taxDueAt20)))
      assert(tentativeTax.value.contains(Dollar(totalTax)))
      assert(tentativeTax.value.contains(taxWithoutNetGains.value.get))
      assert(tentativeTax.value.contains(taxWithNetGains.value.get))
    }
  }
}
