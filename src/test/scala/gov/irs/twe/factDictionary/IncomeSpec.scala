package gov.irs.twe.factDictionary

import gov.irs.factgraph.types.Collection
import gov.irs.factgraph.types.Day
import gov.irs.factgraph.types.Dollar
import gov.irs.factgraph.types.Enum
import gov.irs.factgraph.FactDictionaryForTests
import gov.irs.factgraph.Path
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.prop.TableDrivenPropertyChecks

class IncomeSpec extends AnyFunSuite with TableDrivenPropertyChecks {
  val factDictionary = setupFactDictionary()

  val jobId = "11111111-1111-447e-a94d-0944cc8e3b6b"
  val jobsCollection = Collection(Vector(java.util.UUID.fromString(jobId)))

  val filingStatus = Path("/filingStatus")
  val taxableIncome = Path("/taxableIncome")
  val roundedTaxableIncome = Path("/roundedTaxableIncome")
  val tentativeTaxFromTaxableIncome = Path("/tentativeTaxFromTaxableIncome")
  val jobs = Path("/jobs")
  val adjustedAnnualWageAmount = Path(s"/jobs/#${jobId}/adjustedAnnualWageAmount")
  val standardAnnualWithholdingAmount = Path(s"/jobs/#${jobId}/standardAnnualWithholdingAmount")
  val single = Enum("single", "/filingStatusOptions")
  val mfs = Enum("marriedFilingSeparately", "/filingStatusOptions")
  val mfj = Enum("marriedFilingJointly", "/filingStatusOptions")
  val qss = Enum("qualifiedSurvivingSpouse", "/filingStatusOptions")
  val hoh = Enum("headOfHousehold", "/filingStatusOptions")

  val dataTable = Table(
    ("status", "aawa", "expectedStandardAnnualWithholdingAmount"),
    // Less than $8,000: no withholding
    (single, "7999", "0.00"),
    (mfs, "7999", "0.00"),
    // At least $8,000 but less than $20,800: $0 plus 10% of the excess over $8,000
    (single, "8000", "0.00"),
    (single, "8010", "1.00"),
    (mfs, "20799", "1279.90"),
    // At least $20,800 but less than $60,025: $1,280 plus 12% of the excess over $20,800
    (single, "20800", "1280.00"),
    (single, "20810", "1281.20"),
    (mfs, "60024", "5986.88"),
    // At least $60,025 but less than $117,125: $5,987 plus 22% of the excess over $60,025
    (mfs, "60025", "5987.00"),
    (mfs, "60030", "5988.10"),
    (single, "117124", "18548.78"),
    // At least $117,125 but less than $216,325: $18,549 plus 24% of the excess over $117,125
    (mfs, "117125", "18549.00"),
    (mfs, "117135", "18551.40"),
    (single, "216324", "42356.76"),
    // At least $216,325 but less than $272,550: $42,357 plus 32% of the excess over $216,325
    (single, "216325", "42357.00"),
    (single, "216326", "42357.32"),
    (mfs, "272549", "60348.68"),
    // At least $272,550 but less than $669,375: $60,349 plus 35% of the excess over $272,550
    (single, "272550", "60349.00"),
    (single, "555555", "159400.75"),
    (mfs, "669374", "199237.40"),
    // $669,375 and above: $199,237.75 plus 37% of the excess over $669,375
    (single, "669375", "199237.75"),
    (mfs, "1000000", "321569.00"),
    // Less than $20,300: no withholding
    (mfj, "20299", "0.00"),
    // At least $20,300 but less than $45,900: $0 plus 10% of the excess over $20,300
    (mfj, "20300", "0.00"),
    (qss, "25000", "470.00"),
    (mfj, "45899", "2559.90"),
    // At least $45,900 but less than $124,350: $2,560 plus 12% of the excess over $45,900
    (qss, "45900", "2560.00"),
    (mfj, "73000", "5812.00"),
    (mfj, "124349", "11973.88"),
    // At least $124,350 but less than $238,550: $11,974 plus 22% of the excess over $124,350
    (mfj, "124350", "11974.00"),
    (mfj, "183210", "24923.20"),
    (qss, "238549", "37097.78"),
    // At least $238,550 but less than $436,950: $37,098 plus 24% of the excess over $238,550
    (mfj, "238550", "37098.00"),
    (qss, "333333", "59845.92"),
    (mfj, "436949", "84713.76"),
    // At least $436,950 but less than $549,400: $84,714 plus 32% of the excess over $436,950
    (qss, "436950", "84714.00"),
    (mfj, "498765", "104494.80"),
    (mfj, "549399", "120697.68"),
    // At least $549,400 but less than $813,950: $120,698 plus 35% of the excess over $549,400
    (mfj, "549400", "120698.00"),
    (mfj, "677777", "165629.95"),
    (qss, "813949", "213290.15"),
    // $813,950 and above: $213,290.50 plus 37% of the excess over $813,950
    (mfj, "813950", "213290.50"),
    (qss, "900000", "245129.00"),
    // Less than $16,325: no withholding
    (hoh, "16324", "0.00"),
    // At least $16,325 but less than $34,575: $0 plus 10% of the excess over $16,325
    (hoh, "16325", "0.00"),
    (hoh, "16335", "1.00"),
    (hoh, "34574", "1824.90"),
    // At least $34,575 but less than $85,975: $1,825 plus 12% of the excess over $34,575
    (hoh, "34575", "1825.00"),
    (hoh, "55000", "4276.00"),
    (hoh, "85974", "7992.88"),
    // At least $85,975 but less than $125,425: $7,993 plus 22% of the excess over $85,975
    (hoh, "85975", "7993.00"),
    (hoh, "100000", "11078.50"),
    (hoh, "125424", "16671.78"),
    // At least $125,425 but less than $224,625: $16,672 plus 24% of the excess over $125,425
    (hoh, "125425", "16672.00"),
    (hoh, "153210", "23340.40"),
    (hoh, "224624", "40479.76"),
    // At least $224,625 but less than $280,875: $40,480 plus 32% of the excess over $224,625
    (hoh, "224625", "40480.00"),
    (hoh, "225225", "40672.00"),
    (hoh, "280874", "58479.68"),
    // At least $280,875 but less than $677,675: $58,480 plus 35% of the excess over $280,875
    (hoh, "280875", "58480.00"),
    (hoh, "555555", "154618.00"),
    (hoh, "677674", "197359.65"),
    // $677,675 and above: $197,360 plus 37% of the excess over $677,675
    (hoh, "677675", "197360.00"),
    (hoh, "1000000", "316620.25"),
  )

  test("test standardAnnualWithholdingAmount") {
    forAll(dataTable) { (status, aawa, expectedStandardAnnualWithholdingAmount) =>
      val graph = makeGraphWith(
        factDictionary,
        filingStatus -> status,
        jobs -> jobsCollection,
        adjustedAnnualWageAmount -> Dollar(aawa),
      )

      val actual = graph.get(standardAnnualWithholdingAmount)
      assert(actual.value.contains(Dollar(expectedStandardAnnualWithholdingAmount)))
    }
  }

  test("a jobs income includes bonuses") {
    val allYear = Path(s"/jobs/#$jobId/isAllYear")
    val recentPayPeriodEnd = Path(s"/jobs/#$jobId/mostRecentPayPeriodEnd")
    val recentPayDate = Path(s"/jobs/#$jobId/mostRecentPayDate")
    val payFreq = Path(s"/jobs/#$jobId/payFrequency")
    val weekly = Enum("weekly", "/payFrequencyOptions")

    val amountLastPaycheck = Path(s"/jobs/#$jobId/amountLastPaycheck")
    val mostRecentPayPeriodBonusAmount = Path(s"/jobs/#$jobId/mostRecentPayPeriodBonusAmount")
    val totalFutureBonus = Path(s"/jobs/#$jobId/totalFutureBonus")
    val yearToDateIncome = Path(s"/jobs/#$jobId/yearToDateIncome")

    val graph = makeGraphWith(
      factDictionary,
      filingStatus -> single,
      jobs -> jobsCollection,
      allYear -> true,
      recentPayPeriodEnd -> Day("2027-02-04"),
      recentPayDate -> Day("2027-02-04"),
      Path("/today") -> Day("2027-02-04"),
      payFreq -> weekly,
      amountLastPaycheck -> Dollar(2000),
      mostRecentPayPeriodBonusAmount -> Dollar(1000),
      totalFutureBonus -> Dollar(40000),
      yearToDateIncome -> Dollar(7000),
    )
    assert(graph.get(Path(s"/jobs/#$jobId/isCurrentJob")).value.contains(true))
    assert(graph.get(Path(s"/jobs/#$jobId/totalBonusReceived")).value.contains(Dollar(41000)))
    assert(graph.get(Path(s"/jobs/#$jobId/income")).value.contains(Dollar(94000)))
  }
}
