package gov.irs.twe.factDictionary

import gov.irs.factgraph.types.{ Dollar, Enum }
import gov.irs.factgraph.FactDictionaryForTests
import gov.irs.factgraph.Path
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.prop.TableDrivenPropertyChecks

class ExcessBusinessLossSpec extends AnyFunSuite with TableDrivenPropertyChecks {
  // Assuming setupFactDictionary() and makeGraphWith() are available in the testing environment
  val factDictionary = setupFactDictionary()

  // Define the filing status boolean fact for threshold calculation (as used in the XML)
  val single = Enum("single", "/filingStatusOptions")
  val mfs = Enum("marriedFilingSeparately", "/filingStatusOptions")
  val mfj = Enum("marriedFilingJointly", "/filingStatusOptions")
  val qss = Enum("qualifiedSurvivingSpouse", "/filingStatusOptions")
  val hoh = Enum("headOfHousehold", "/filingStatusOptions")

  // Test data table for Form 461 calculation scenarios.
  // We minimize the variable inputs by setting most Line 9 dependencies to zero,
  // focusing on the primary loss drivers (netSelfEmploymentIncomeTotal, nonRentalRoyaltyScheduleEIncome).
  val dataTable = Table(
    (
      "status",
      "netSelfEmploymentIncomeTotal",
      "nonRentalRoyaltyScheduleEIncome",
      "expectedExcessBusinessLossAdjustment",
    ),
    (mfj, "-50000", "0", "0.00"),
    (mfj, "0", "300000", "36000.00"),
    (mfj, "-313000", "0", "49000.00"),
    (mfj, "0", "313000", "49000.00"),
    (mfj, "-314000", "0", "50000.00"),
    (mfj, "0", "314000", "50000.00"),
    (mfj, "-200000", "100000", "36000.00"),
    (mfj, "-200000", "113000", "49000.00"),
    (mfj, "-300000", "300000", "336000.00"),
    (mfj, "-350000", "-10000", "76000.00"),
    (single, "-100000", "0", "0.00"),
    (single, "0", "600000", "72000.00"),
    (single, "-626000", "0", "98000.00"),
    (single, "0", "626000", "98000.00"),
    (single, "-627000", "0", "99000.00"),
    (single, "0", "627000", "99000.00"),
    (single, "-300000", "300000", "72000.00"),
    (single, "-400000", "226000", "98000.00"),
    (single, "-500000", "500000", "472000.00"),
    (single, "-700000", "-50000", "122000.00"),

    // large SE income losses
    (single, "-600000", "0", "72000.00"),
    (single, "-800000", "0", "272000.00"),
    (single, "-300000", "400000", "172000.00"),
    (mfj, "-300000", "0", "36000.00"),
    (mfj, "-313000", "0", "49000.00"),
    (mfj, "-500000", "0", "236000.00"),

    // large SE income loss with large Schedule E income
    (mfj, "-200000", "300000", "236000.00"),

    //    large schedule E income, large SE income
    (mfj, "100000", "50000", "0.00"),
    //    large schedule E income, no SE income
    (mfj, "0", "400000", "136000.00"),
  )

  test("test excess business loss scenarios for Form 461") {
    forAll(dataTable) {
      (
          status,
          netSelfEmploymentIncomeTotal,
          nonRentalRoyaltyScheduleEIncome,
          expectedExcessBusinessLossAdjustment,
      ) =>
        // Define all dependencies required by the XML, setting non-variable ones to 0
        val graph = makeGraphWith(
          factDictionary,
          Path("/filingStatus") -> status,
          Path("/netSelfEmploymentIncomeTotal") -> Dollar(netSelfEmploymentIncomeTotal),
          Path("/nonRentalRoyaltyScheduleEIncome") -> Dollar(nonRentalRoyaltyScheduleEIncome),
          // Set Line 9 dependencies not in the table to zero for consistent testing
          Path("/shortTermCapitalGainsIncome") -> Dollar("0"),
          Path("/longTermCapitalGainsIncome") -> Dollar("0"),
          Path("/sCorpPassiveIncome") -> Dollar("0"),
          Path("/sCorpNonPassiveIncome") -> Dollar("0"),
          Path("/rentalIncome") -> Dollar("0"),
          Path("/royaltyIncome") -> Dollar("0"),
        )
        val actual = graph.get("/excessBusinessLossAdjustment")
        assert(actual.value.contains(Dollar(expectedExcessBusinessLossAdjustment)))

    }
  }
}
