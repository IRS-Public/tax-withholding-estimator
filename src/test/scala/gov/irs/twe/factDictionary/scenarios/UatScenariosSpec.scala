/* UAT Testing Scenarios
 *
 * Each test pulls a scenario column from the UAT Spreadsheet, converts it into a Fact Graph, then
 * verifies that the Fact Graph calculation matches both the spreadsheet and an expected value.
 *
 * The column chosen automatically corresponds to the test name, which matches the value on row B of
 * the spreadsheet. For instance, the scenario "Single filer, new job" is the fifth column of the
 * spreadsheet (Column E in Excel/LibreOffice). The test harness finds that column based on the test
 * name, and then loads passes it to the test for assertions.
 *
 * We have two assertions: `assertEquals` and `assertOffset`. Asserting that the fact graph
 * calculation differs from the spreadsheet by some amount makes no normative statements about
 * whether the fact graph or the spreadsheet is "correct" in its estimation value; it merely reifies
 * that the disparity exists.
 *
 * These assertions also require the tester to hard-code the expected value. This ensures that the
 * test is actually testing the scenario that they think it is. It also aids with merge conflicts:
 * without it, big subsections of the test bodies look identical to git and it gets confused.
 *
 * If you want to add a new test, you might need to edit `Scenario.scala`, which owns the mappings
 * between rows from the spreadsheet and fact paths.
 */
package gov.irs.twe.factDictionary.scenarios
import gov.irs.factgraph.types.Dollar
import gov.irs.twe.scenarios
import gov.irs.twe.scenarios.{ JOB_1_ID, JOB_2_ID, JOB_3_ID }
import gov.irs.twe.scenarios.Scenario
import org.scalatest.funsuite
import os.Path
import scala.math.Fractional.Implicits.infixFractionalOps

class UatScenariosSpec extends funsuite.FixtureAnyFunSuite {
  val CSV_ROOT: Path = os.pwd / "src" / "test" / "resources" / "csv"
  val UAT_SHEET: Path = CSV_ROOT / "TWE_testscenarios.csv"

  case class FixtureParam(scenario: scenarios.Scenario)

  // Calls each test with a "fixture" parameter that contains the scenario named by the test
  // https://www.scalatest.org/scaladoc/3.2.19/org/scalatest/funsuite/AnyFunSuite.html
  def withFixture(test: OneArgTest) = {
    val scenario = scenarios.loadScenarioByName(UAT_SHEET, test.name)
    val fixture = FixtureParam(scenario)
    withFixture(test.toNoArgTest(fixture))
  }

  // Column B
  test("Single, OB3, itemized") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 156000)
    scenario.assertEquals("/agi", 154587)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 17739)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 30000)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 13665)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 13600)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 10839)
    scenario.assertEquals("/qualifiedTipDeduction", 9600)
    scenario.assertEquals("/totalNonRefundableCredits", 6900)
    scenario.assertEquals("/totalCtcAndOdc", 6900)
    scenario.assertEquals("/overtimeCompensationDeduction", 4600)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 3717)
    scenario.assertEquals("/selfEmploymentTax", 2826)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 0)

    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#$JOB_1_ID/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 5)

    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 13955)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 3)

    scenario.assertEquals("/additionalMedicareTax", 0)
  }

  // Column C
  test("Single, OB3, itemized, no SSN") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 156000)
    scenario.assertEquals("/agi", 154587)
    scenario.assertEquals("/taxableIncome", 120870)
    scenario.assertEquals("/standardOrItemizedDeduction", 30000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 30000)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 21368)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 24194)
    // scenario.assertEquals("/totalEndOfYearProjectedWithholding", 16600)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 21368)
    scenario.assertEquals("/qualifiedTipDeduction", 0)
    scenario.assertEquals("/totalNonRefundableCredits", 0)
    scenario.assertEquals("/totalCtcAndOdc", 0)
    scenario.assertEquals("/overtimeCompensationDeduction", 0)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 3717)
    scenario.assertEquals("/selfEmploymentTax", 2826)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 0)
    scenario.assertEquals("/additionalMedicareTax", 0)

    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 112)

    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 1470)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 56)
  }

  // Column R
  test("MFJ, high itemized deductions (mortgage interest, SALT, charity, medical)") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 820000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 10000)
    scenario.assertEquals("/medicalAndDentalExpensesTotal", 3500)
    scenario.assertEquals("/standardOrItemizedDeduction", 42476)
    scenario.assertEquals("/taxableIncome", 777524)
    scenario.assertEquals("/additionalMedicareTax", 5130)
    scenario.assertEquals("/totalNonRefundableCredits", 5000)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 154000)
    scenario.assertOffset("/totalTaxNetRefundableCredits", 207776, 1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 9276)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 2980)
  // Manual Pub15 validation - pending multi-year withholding logic
  }

  // Column S
  test("Single, wages + tips + overtime + car loan interest") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 104000)
    scenario.assertEquals("/agi", 104000)
    scenario.assertEquals("/qualifiedTipDeduction", 10000)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 8200)
    scenario.assertEquals("/overtimeCompensationDeduction", 6000)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 0)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 8000)
    scenario.assertEquals("/taxableIncome", 63200)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 8451)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 8451)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 13000)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 8451)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 1359)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 24200)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column X
  test("MFS, No tax on tips, No tax on overtime, SALT, phased out") { td =>
    val scenario = td.scenario
    scenario.graph.set("/wantsStandardDeduction", false)
    scenario.assertEquals("/incomeTotal", 256000)
    scenario.assertEquals("/agi", 256000)
    scenario.assertEquals("/taxableIncome", 236325)
    scenario.assertEquals("/standardOrItemizedDeduction", 19675)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 19675)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 51317)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 52496)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 64800)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 51317)
    scenario.assertEquals("/qualifiedTipDeduction", 0)
    scenario.assertEquals("/totalNonRefundableCredits", 0)
    scenario.assertEquals("/totalCtcAndOdc", 0)
    scenario.assertEquals("/overtimeCompensationDeduction", 0)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 0)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/seniorDeduction", 0)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 0)
    scenario.assertEquals("/additionalMedicareTax", 1179)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 1722, -14)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 271)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 1353, 14)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 108)
  }

  // Column U
  // pending updated spreadsheet with derivation for LLC
  test("MFJ, college student dependent + tuition payments") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 104000)
    scenario.assertEquals("/agi", 104000)
    scenario.assertEquals("/taxableIncome", 70800)
    scenario.assertEquals("/totalCtcAndOdc", 500)
    scenario.assertEquals("/americanOpportunityCredit", 900)
    scenario.assertEquals("/educationCreditLimitWorksheetLine7", 1350)
    scenario.assertEquals("/totalRefundableCredits", 900)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 2736)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

  }

  // Column AK
  test("MFJ,  salary, pension, zero deduction, itemized") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 262000)
    scenario.assertEquals("/agi", 262000)
    scenario.assertEquals("/taxableIncome", 197960)
    scenario.assertEquals("/totalNonRefundableCredits", 0)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 456)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4aWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/pensions/#${JOB_1_ID}/w4pLine4bWithSplitWithholdingStrategy", 16037, -46)
    scenario.assertOffset(s"/pensions/#${JOB_1_ID}/w4pLine4cWithSplitWithholdingStrategy", 248, 1)
    scenario.assertEquals(s"/jobs/#$JOB_2_ID/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#$JOB_2_ID/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#$JOB_2_ID/w4Line4bWithSplitWithholdingStrategy", 14803, 46)
    scenario.assertOffset(s"/jobs/#$JOB_2_ID/w4Line4cWithSplitWithholdingStrategy", 106, 1)

  }

  // Column AL
  test("MFJ,  salary, pension, phased out deduction, one SSN") { td =>
    val scenario = td.scenario
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4aWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/pensions/#${JOB_1_ID}/w4pLine4bWithSplitWithholdingStrategy", 5398, -16)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4cWithSplitWithholdingStrategy", 248)
    scenario.assertEquals("/incomeTotal", 162000)
    scenario.assertEquals("/agi", 162000)
    scenario.assertEquals("/taxableIncome", 118420)
    scenario.assertEquals("/totalNonRefundableCredits", 0)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
  }

  // Column D
  test("Married filing jointly, salary, 1 child, multiple incomes, car loan interest") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 249000)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 34215)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 200)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 112, -1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 322)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 88, 1)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 129)
  }

  // Column E
  test("Single filer, new job") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 124000)
    scenario.assertEquals("/taxableIncome", 107400)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 3500)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 37)
  }

  // Column F
  test("Single, low wages, 2 dependents") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 22786)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 618)
    scenario.assertOffset("/totalEndOfYearProjectedWithholding", 455.71, .29)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 940)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

    assert(scenario.graph.get("/cannotZeroOutRefundDueToExcessWithholding").get == true)
  }

  // Column G
  test("Head of Household, wages only") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 31200)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 628)
    scenario.assertEquals("/additionalCtc", 3600)
    scenario.assertOffset("/earnedIncomeCredit", 6169, 6)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 627, 1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

    assert(scenario.graph.get("/cannotZeroOutRefundDueToExcessWithholding").get == true)
  }

  // Column H
  test("Single, Social Security + part-time wages, senior deduction") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 57950)
    scenario.assertEquals("/agi", 57950)
    scenario.assertEquals("/taxableIncome", 33250)
    scenario.assertEquals("/totalNonRefundableCredits", 1000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 469)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 10850)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column I
  test("Single, self-employed income, IRA contributions") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 49328)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 3346)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 3269)
    scenario.assertEquals("/selfEmploymentTax", 2543)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 12182, 1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 146)
  }

  // Column J
  test("Single, wages + dividends + interest + student loan interest") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 51300)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 3551)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 750)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 4500)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column K
  test("Single, low wages, no dependents, EITC eligible") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 15600)
    scenario.assertOffset("/earnedIncomeCredit", 348, 1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

    assert(scenario.graph.get("/cannotZeroOutRefundDueToExcessWithholding").get == true)
  }

  // Column L
  test("Single, wages + overtime income") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 98800)
    scenario.assertEquals("/taxableIncome", 75200)
    scenario.assertEquals("/overtimeCompensationDeduction", 7000)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 11091)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 7000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 5)
  }

  // Column M
  test("Single, wages + tip income") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 98800)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 7131)
    scenario.assertEquals("/qualifiedTipDeduction", 25000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 589)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 25000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column N
  test("Single, wages + short term gains + investment income") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 138000)
    scenario.assertEquals("/taxableIncome", 121400)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 21225)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 34000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 65)
  }

  // Column O
  test("Single, wages + rental income") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 131000)
    scenario.assertEquals("/agi", 131000)
    scenario.assertEquals("/taxableIncome", 109000)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 18522)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 15600)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 18522)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 18522)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 5400)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 21600)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 20)
  }

  // Column P
  test("Single, high wages +Cap Gains + Investment") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 682000)
    scenario.assertEquals("/agi", 667000)
    scenario.assertEquals("/taxableIncome", 648139)
    scenario.assertEquals("/totalNonRefundableCredits", 5000)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/additionalMedicareTax", 3708)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 760)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 186573)
    // Manual Pub15 validation - pending multi-year withholding logic
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 52739)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 1530)
  }

  // Column Q
  test("Single, high wages +Cap Gains + Investment, overall limitation") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 682000)
    scenario.assertEquals("/agi", 667000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 10000)
    scenario.assertEquals("/taxableIncome", 648139)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 760)
    scenario.assertEquals("/additionalMedicareTax", 3708)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 186573)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 182105)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 52739)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 1530)
    // Manual Pub15 validation - pending multi-year withholding logic
  }

  // Column T
  test("Single, wages + HSA + IRA + educator expenses") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 57200)
    scenario.assertEquals("/agi", 53850)
    scenario.assertEquals("/taxableIncome", 37250)
    scenario.assertEquals("/totalNonRefundableCredits", 0)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 292)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 3350)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column V
  test("Single, wages + foreign investment income") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 119000)
    scenario.assertEquals("/agi", 119000)
    scenario.assertEquals("/taxableIncome", 102400)
    scenario.assertEquals("/totalNonRefundableCredits", 5000)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 4499)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 15000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column W
  test("Self-employed filer with business credit-eligible expenses") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 134587)
    scenario.assertEquals("/taxableIncome", 103545)
    scenario.assertEquals("/standardOrItemizedDeduction", 24925)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 6117)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 10850)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 13676)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 2826)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 4041)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 24470)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column Z
  test("MFJ, High Income, 1 child, Multi, Car loan") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 242571)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 1400)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 1400)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 49)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4cWithSplitWithholdingStrategy", 25)
  }

  // Column AA
  test("Single, SS, part time, senior deduction") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 32880)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 324)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 1220)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
    // Scenario-specific assertions
    scenario.assertEquals("/seniorDeduction", 6000)
  }

  // Column AB
  test("Single, low wages, EITC, no dependents") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 13000)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
    // Scenario-specific assertions
    scenario.assertOffset("/earnedIncomeCredit", 547, 1)

    assert(scenario.graph.get("/cannotZeroOutRefundDueToExcessWithholding").get == true)
  }

  // Column AC
  test("SE, Wages, QBI") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 79881)
    scenario.assertOffset("/totalTaxNetRefundableCredits", 11479, 1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 22305, -1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 207)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 5576)
  }

  // Column AD
  test("MFJ, high itemized deductions (mortgage, SALT, charity, medical)") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 269714)
    scenario.assertOffset("/totalTaxNetRefundableCredits", 31156, 1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 35622)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 30)
  }

  // Column AF
  test("Single, salary, full deduction") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 52000)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 3023)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 156)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 8100)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column AG
  test("Single, salary, partial deduction, standard") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 112000)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 14237)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 5880)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 39)
  }

  // Column AH
  test("Single, pension, SS, partial deduction, standard") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 100800)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 11619)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine3WithSplitWithholdingStrategy", 2786)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4aWithSplitWithholdingStrategy", 34248)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4cWithSplitWithholdingStrategy", 0)
  }

  // Column AI
  test("Single, salary, full deduction, itemized") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 60000)
    scenario.assertEquals("/agi", 60000)
    assert(scenario.graph.get("/totalDeductionsNetQBI").value.get == 30700)
    scenario.assertEquals("/taxableIncome", 29300)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 15000)
    scenario.assertEquals("/seniorDeduction", 6000)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 3263)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 3263)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 3263)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 4800)

    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine3WithSplitWithholdingStrategy", 1534)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4bWithSplitWithholdingStrategy", 14100)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4cWithSplitWithholdingStrategy", 0)
  }

  // Column AJ
  test("MFJ, salary, full deduction, standard") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 81500)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 4363)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 324)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 10200)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column AM
  test("HH, pension, partial deduction, standard") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 84000)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 966)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine3WithSplitWithholdingStrategy", 5565)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4bWithSplitWithholdingStrategy", 9660)
    scenario.assertEquals(s"/pensions/#${JOB_1_ID}/w4pLine4cWithSplitWithholdingStrategy", 0)
  }

  // Column AN
  test("MFS, wage, partial deduction, itemized") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 168000)
    scenario.assertEquals("/seniorDeduction", 420)
    // this scenario expects users to choose their deduction method in spite of deduction values.
    // user selection of dediction method is not supported in TWE 2.0.
    // this scenario is effectively out of scope, and therefore assertions on W4 values cannot be made.
  }

  // Column AP
  test("Single, full tip deduction") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 78000)
    scenario.assertEquals("/agi", 78000)
    scenario.assertEquals("/taxableIncome", 51400)
    scenario.assertEquals("/totalNonRefundableCredits", 0)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 562, 1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 10000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column AQ
  test("Single, partial deduction") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 156000)
    scenario.assertEquals("/agi", 156000)
    scenario.assertEquals("/taxableIncome", 130000)
    scenario.assertEquals("/totalNonRefundableCredits", 0)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/qualifiedTipDeduction", 9400)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 9400)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 92)
  }

  // Column AR
  test("Single, two tipped jobs") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 186000)
    scenario.assertEquals("/agi", 186000)
    scenario.assertEquals("/taxableIncome", 153000)
    scenario.assertEquals("/totalNonRefundableCredits", 0)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/qualifiedTipDeduction", 16400)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 16400)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 162)
  }

  // Column AS
  test("MFJ, two tipped jobs, no SSN user") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 260000)
    scenario.assertEquals("/agi", 260000)
    scenario.assertEquals("/taxableIncome", 214800)
    scenario.assertEquals("/totalNonRefundableCredits", 0)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/additionalMedicareTax", 90)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals("/qualifiedTipDeduction", 12000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 7200)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 335)

    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4bWithSplitWithholdingStrategy", 4800)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4cWithSplitWithholdingStrategy", 112)
  }

  // Column AT
  test("MFJ, three tipped jobs, max") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 360000)
    scenario.assertEquals("/agi", 360000)
    scenario.assertEquals("/taxableIncome", 301000)
    scenario.assertEquals("/totalNonRefundableCredits", 4600)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/additionalMedicareTax", 990)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals("/qualifiedTipDeduction", 19000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 2549)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 15480)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line3WithSplitWithholdingStrategy", 1699)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4bWithSplitWithholdingStrategy", 10320)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column AU
  test("HH, two tipped jobs, itemized") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 186000)
    scenario.assertEquals("/agi", 181000)
    scenario.assertEquals("/taxableIncome", 134175)
    scenario.assertEquals("/totalNonRefundableCredits", 4600)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals("/qualifiedTipDeduction", 21900)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 12192)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 26900)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

    // regression prevention sanity check
    scenario.graph.set("/wantsStandardDeduction", false)
    assert(scenario.graph.get("/standardOrItemizedDeductionForQBIDeduction").hasValue)
  }

  // Column AW
  test("Single, 1 job, factor 2, partial deduction") { td =>
    {
      val scenario = td.scenario

      scenario.assertEquals("/agi", 156000)
      scenario.assertEquals("/overtimeCompensationDeduction", 9400)
      scenario.assertEquals("/taxableIncome", 130000)
      scenario.assertEquals("/totalTaxNetRefundableCredits", 23559)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 380)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 9400)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
    }
  }

  // Column AX
  test("Single, 1 job, factor 1.5, partial deduction") { td =>
    {
      val scenario = td.scenario
      scenario.assertEquals("/agi", 254650)
      scenario.assertEquals("/overtimeCompensationDeduction", 2100)
      scenario.assertEquals("/taxableIncome", 235950)
      scenario.assertEquals("/totalTaxNetRefundableCredits", 51737)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 7450)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 10)
    }
  }

  // Column AY
  test("Single, 2 jobs,  partial deduction") { td =>
    {
      val scenario = td.scenario
      scenario.assertEquals("/agi", 186000)
      scenario.assertEquals("/overtimeCompensationDeduction", 3900)
      scenario.assertEquals("/taxableIncome", 165500)
      scenario.assertEquals("/totalTaxNetRefundableCredits", 32079)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 3900)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 92)
    }
  }

  // Column AZ
  test("MFj, 2 jobs, maximum deduction") { td =>
    {
      val scenario = td.scenario
      scenario.assertEquals("/agi", 186000)
      scenario.assertEquals("/overtimeCompensationDeduction", 7500)
      scenario.assertEquals("/taxableIncome", 145300)
      scenario.assertEquals("/totalTaxNetRefundableCredits", 21049)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 209)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 7500)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
    }
  }

  // Column BA
  test("MFj, 2 jobs, phased out deduction, no SSN spouse") { td =>
    {
      val scenario = td.scenario
      scenario.assertEquals("/agi", 356000)
      scenario.assertEquals("/overtimeCompensationDeduction", 14400)
      scenario.assertEquals("/taxableIncome", 308400)
      scenario.assertEquals("/totalTaxNetRefundableCredits", 59688)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 14400)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 670)
    }
  }

  // Column BB
  test("HH, 1 job, tips and OT") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 156000)
    scenario.assertEquals("/taxableIncome", 97275)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 11771)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 3468)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 33800)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column BC
  test("MFS, 1 job, tips and OT") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 156000)
    scenario.assertEquals("/overtimeCompensationDeduction", 0)

    scenario.assertEquals("/taxableIncome", 139400)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 23794)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 1004)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column BE
  test("Single, phasedout deduction") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 104000)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 12191)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 7200)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 7200)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 528)
  }

  // Column BF
  test("Single, zero deduction") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 152000)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 24855)
    scenario.assertEquals("/studentLoanInterestDeduction", 0)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 3815)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 2000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column BG
  test("MFS, phased out, no SSN, CTC") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 104000)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 12191)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 7200)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 7200)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 43)
  }

  // Column BH
  test("MFJ, max amount deduction") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 104000)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 6787)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 10000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 654)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 10000)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column BI
  test("HH,  phased out deduction, CTC, QBI") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 172587)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 25035)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 0)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 3717)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 14870)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 244)
  }

  // Column BK
  test("Single, one child, non-refundable") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 52000)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 3995)
    scenario.assertEquals("/totalCtcAndOdc", 2300)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 3992)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

    assert(scenario.graph.get("/cannotZeroOutRefundDueToExcessWithholding").get == true)
  }

  // Column BL
  test("Single, one child, refundable partial") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 38429)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 2363)
    scenario.assertEquals("/totalCtcAndOdc", 2300)
    scenario.assertEquals("/earnedIncomeCredit", 2373)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 3992)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

    assert(scenario.graph.get("/cannotZeroOutRefundDueToExcessWithholding").get == true)
  }

  // Column BM
  test("MFJ, 3 children, one SSN, full refundable") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 31729)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 0)
    scenario.assertEquals("/totalCtcAndOdc", 0)
    scenario.assertEquals("/additionalCtc", 5389)
    scenario.assertOffset("/earnedIncomeCredit", 7179, -1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 1210)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 6700)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

    assert(scenario.graph.get("/cannotZeroOutRefundDueToExcessWithholding").get == true)
  }

  // Column BN
  test("HH,1 child, non-refundable") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 52000)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 2884)
    scenario.assertEquals("/totalCtcAndOdc", 1834)
    scenario.assertOffset("/totalRefundableCredits", 666, 4)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 2884)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column BO
  test("MFS, 2 child, no SSN") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 52000)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 3995)
    scenario.assertEquals("/totalCtcAndOdc", 0)
    scenario.assertOffset("/totalRefundableCredits", 200, 4)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 1)
  }

  // Column BQ
  test("Single, Full QBI, under threshold") { td =>
    val scenario = td.scenario

    // CSV has $3,532 for SE tax deduction (7065/2 rounded down) where as we have 3,533 (7065/2 rounded up)
    scenario.assertOffset("/agi", 176467, 1)
    scenario.assertEquals("/taxableIncome", 150574)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 35562)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 28497)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 7065)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 9759, 4)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 37174)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

    scenario.assertOffset("/qualifiedBusinessIncomeDeduction", 9293, 1)
  }

  // Column BR
  test("Single, small QBI, under threshold") { td =>
    val scenario = td.scenario

    scenario.assertEquals("/agi", 130836)
    scenario.assertEquals("/taxableIncome", 114069)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 167)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 19863)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 19736)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 127)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 7056, 2)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 669)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

  }

  // Column BS
  test("Single, 1k QBI, under threshold") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 131022)
    scenario.assertEquals("/taxableIncome", 114022)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 400)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 19724)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 19879)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 155)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 6906, -6)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 622)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column BT
  test("Single, 10k QBI, over low threshold") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 224866)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 1973)
    scenario.assertEquals("/taxableIncome", 206293)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 41869)
    scenario.assertEquals("/selfEmploymentTax", 268)
    scenario.assertEquals("/additionalMedicareTax", 218)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 42355)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 7893)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 493)
  }

  // Column BU
  test("Single, QBI, over high threshold") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 299732)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals("/taxableIncome", 282732)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 400)
    scenario.assertEquals("/selfEmploymentTax", 536)
    scenario.assertEquals("/additionalMedicareTax", 436)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertOffset("/tentativeTaxNetNonRefundableCredits", 66713, 0)
    scenario.assertOffset("/totalTaxNetRefundableCredits", 67685, 0)

    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 69332)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 35)
  }

  // Column BV
  test("MFJ, QBI full, under threshold") { td =>
    val scenario = td.scenario
    // CSV has $3,532 for SE tax deduction (7065/2 rounded down) where as we have 3,533 (7065/2 rounded up)
    scenario.assertOffset("/agi", 254467, 1)
    scenario.assertEquals("/taxableIncome", 211974)
    scenario.assertOffset("/qualifiedBusinessIncomeDeduction", 9293, 1)
    scenario.assertEquals("/standardOrItemizedDeduction", 33200)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 28817)
    scenario.assertEquals("/selfEmploymentTax", 7065)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals("/additionalMedicareTax", 38)
    scenario.assertOffset("/totalTaxNetRefundableCredits", 35920, 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 1722, 1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 37174)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column BW
  test("HH, partial QBI, over low threshold") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 287330)
    scenario.assertEquals("/taxableIncome", 257985)
    scenario.assertEquals("/standardOrItemizedDeduction", 24925)
    scenario.assertOffset("/qualifiedBusinessIncomeDeduction", 4420, 0)
    scenario.assertEquals("/selfEmploymentTax", 1339)
    scenario.assertEquals("/netInvestmentIncomeTax", 1140)
    scenario.assertEquals("/additionalMedicareTax", 488)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 74910)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

    scenario.assertOffset("/tentativeTaxNetNonRefundableCredits", 53879, 0)
    scenario.assertOffset("/tentativeTaxFromTaxableIncome", 56379, 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 56379)

    assert(scenario.graph.get("/cannotZeroOutRefundDueToExcessWithholding").get == true)
  }

  // Column BX
  test("MFS, partial QBI, over high threshold") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 357330)
    scenario.assertEquals("/taxableIncome", 340330)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 400)
    scenario.assertEquals("/additionalMedicareTax", 1163)
    scenario.assertEquals("/selfEmploymentTax", 1339)
    scenario.assertEquals("/netInvestmentIncomeTax", 3800)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 86872)
    scenario.assertOffset("/totalTaxNetRefundableCredits", 93174, 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 49214, 1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 148930)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column BZ
  test("Single, SALT under 10k") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 530000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 9000)

    scenario.assertEquals("/taxableIncome", 513400)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 1219)
  }

  // Column CA
  test("HH, SALT, phased out under 40k") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 530000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 32900)
    scenario.assertEquals("/taxableIncome", 497100)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 7975)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 680)
  }

  // Column CB
  test("QW, SALT, max amount") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 500000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 40400)
    scenario.assertEquals("/taxableIncome", 459600)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 101158)
    scenario.assertEquals("/standardOrItemizedDeduction", 40400)
    scenario.assertEquals("/additionalMedicareTax", 2700)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 109000)

    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 7200)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 616)
  }

  // Column CC
  test("MFJ, no phase out") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 230000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 35000)
    scenario.assertEquals("/taxableIncome", 195000)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 31983)
    scenario.assertEquals("/standardOrItemizedDeduction", 35000)

    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 1800)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 762)

  }

  // Column CD
  test("MFj, SALT, phased out down to 10k") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 634000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 10000)
    scenario.assertEquals("/taxableIncome", 600800)
    scenario.assertEquals("/standardOrItemizedDeduction", 33200)

    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 397)

    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 159)
  }

  // Column CE
  test("MFS, SALT, phased out") { td =>
    val scenario = td.scenario
    scenario.graph.set("/wantsStandardDeduction", false)
    scenario.assertEquals("/agi", 256000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 19675)
    scenario.assertEquals("/taxableIncome", 236325)
    scenario.assertEquals("/standardOrItemizedDeduction", 19675)

    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 1722, -14)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 314)

    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 1353, 14)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 126)
  }

  // Column CF
  test("MFS, SALT, phased out to min") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/agi", 412000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 5000)
    scenario.assertEquals("/taxableIncome", 395400)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 108730)
    scenario.assertEquals("/additionalMedicareTax", 2583)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 96000)

    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 415)

    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 415)
  }

  // Column CJ
  test("Single, No tax on overtime, factor 2, itemized,SSN") { td =>
    {
      val scenario = td.scenario

      scenario.assertEquals("/agi", 154587)
      scenario.assertEquals("/taxableIncome", 106695)

      scenario.assertEquals("/qualifiedTipDeduction", 9600)
      scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 3717)
      scenario.assertEquals("/overtimeCompensationDeduction", 3350)
      assert(scenario.graph.get("/ctcEligibleDependents").value.get === 3) // This is calculated from multiple rows
      scenario.assertEquals("/totalTaxNetRefundableCredits", 13940)

      // Pending spreadsheet update: it expects 2505 which appears to do using
      // the old strategy of using the standard witholding amount of 270.19
      scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 2369, -1)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)

      // Pending spreadsheet update: it expects 724 which appears to do using
      // the old strategy of using the standard witholding amount of  78.08
      scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 1184)
      scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 12705)
      scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
    }
  }

  // Column CK
  test("HH, 2 jobs") { td =>
    {
      val scenario = td.scenario

      scenario.assertEquals("/agi", 155000)
      scenario.assertEquals("/overtimeCompensationDeduction", 7250)
      assert(scenario.graph.get("/ctcEligibleDependents").value.get === 2) // This is calculated from multiple rows
      scenario.assertEquals("/taxableIncome", 122825)
      scenario.assertEquals("/totalTaxNetRefundableCredits", 15366)

      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 7250)
      scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 16)
    }
  }

  // Column CL
  // pending spreadsheet with updated derivation of non-MFS ceiling for phaseout
  test("Single, MIP phased out") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 137000)
    scenario.assertEquals("/agi", 106505)
    scenario.assertEquals("/taxableIncome", 84854)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 14203)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 13214)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 13214)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 13000)
    scenario.assertEquals("/overtimeCompensationDeduction", 3750)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 1301)
    scenario.assertEquals("/qualifiedMortgageInsurancePremiumDeductionTotal", 1500)
    scenario.assertEquals("/selfEmploymentTax", 989)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 28546)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 47)

  }

  // Column CM
  test("MFS, MIP phased out") { td =>
    val scenario = td.scenario
    scenario.graph.set("/wantsStandardDeduction", false)
    scenario.assertEquals("/incomeTotal", 52000)
    scenario.assertEquals("/agi", 52000)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 9500)
    scenario.assertEquals("/medicalAndDentalExpensesTotal", 3100)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 2600)
    scenario.assertEquals("/totalNonRefundableCredits", 2300)
    scenario.assertEquals("/totalCtcAndOdc", 2300)
    scenario.assertEquals("/qualifiedMortgageInsurancePremiumDeductionTotal", 1320)
    scenario.assertEquals("/taxableIncome", 30840)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 3443)
    scenario.assertOffset("/totalTaxNetRefundableCredits", 943, -4)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 1143)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 2803, 5)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 4560)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
    // Manual Pub15 validation - pending multi-year withholding logic
  }

  // Column CN
  test("MFJ, adoption 1 child full") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 167000)
    scenario.assertEquals("/agi", 163114)
    scenario.assertEquals("/taxableIncome", 110778)
    scenario.assertEquals("/selfEmploymentTax", 7771)
    scenario.assertEquals("/seniorDeduction", 5213)
    scenario.assertEquals("/totalCtcAndOdc", 2300)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 9500)
    scenario.assertEquals("/adoptionCreditNonRefundable", 11154)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 10223)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 13454)
    scenario.assertEquals("/totalRefundableCredits", 5280)
    scenario.assertOffset("/totalNonRefundableCredits", 13454, 0)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 2491)

    // Should be 2544, but the differences in the adoptionCreditNonRefundable and totalNonRefundableCredits
    // appear to result in a different `/taxGap` which affects Line 3.
    scenario.assertOffset(s"/jobs/#$JOB_1_ID/w4Line3WithSplitWithholdingStrategy", 1880, 969)
    scenario.assertEquals(s"/jobs/#$JOB_1_ID/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#$JOB_1_ID/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#$JOB_1_ID/w4Line4cWithSplitWithholdingStrategy", 0)
    // Should be 3649, but the differences in the adoptionCreditNonRefundable and totalNonRefundableCredits
    // appear to result in a different `/taxGap` which affects Line 3.
    scenario.assertEquals(s"/pensions/#$JOB_2_ID/w4pLine3WithSplitWithholdingStrategy", 3288)
    scenario.assertEquals(s"/pensions/#$JOB_2_ID/w4pLine4aWithSplitWithholdingStrategy", 31978)
    scenario.assertEquals(s"/pensions/#$JOB_2_ID/w4pLine4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/pensions/#$JOB_2_ID/w4pLine4cWithSplitWithholdingStrategy", 0)
  }

  // Column CO
  test("MFJ, adoption 2 children phasedout") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 286200)
    scenario.assertEquals("/agi", 282314)
    scenario.assertEquals("/taxableIncome", 225503)
    scenario.assertEquals("/standardOrItemizedDeduction", 42588)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 38839)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 28000)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 14223)
    scenario.assertEquals("/selfEmploymentTax", 7771)
    scenario.assertEquals("/totalCtcAndOdc", 6900)
    scenario.assertEquals("/netInvestmentIncomeTax", 1228)
    scenario.assertEquals("/studentLoanInterestDeduction", 0)
    scenario.assertEquals("/seniorDeduction", 0)
    scenario.assertEquals("/qualifiedTipDeduction", 0)
    scenario.assertEquals("/qualifiedPersonalVehicleLoanInterestDeduction", 0)
    scenario.assertEquals("/overtimeCompensationDeduction", 0)
    scenario.assertEquals("/medicalAndDentalExpensesTotal", 0)
    scenario.assertEquals("/earnedIncomeCredit", 0)
    scenario.assertEquals("/adoptionCreditRefundable", 10560)
    scenario.assertEquals("/adoptionCreditNonRefundable", 11396)
    scenario.assertEquals("/totalNonRefundableCredits", 18296)
    scenario.assertEquals("/totalRefundableCredits", 10560)
    scenario.assertEquals("/tentativeTaxNetNonRefundableCredits", 20543)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 18982)

    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 3752)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 71503)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0, 0)

    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 3002)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 0, 0)
    // Manual Pub15 validation - pending multi-year withholding logic
  }

  // Column CP
  test("MFJ, high income, itemized, charity, adoption") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 800000)
    scenario.assertEquals("/agi", 789403)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 10000)
    scenario.assertEquals("/netInvestmentIncomeTax", 6080)
    scenario.assertEquals("/additionalMedicareTax", 3407)
    scenario.assertEquals("/qualifiedBusinessIncomeDeduction", 400)
    scenario.assertEquals("/selfEmploymentTax", 21194)
    scenario.assertEquals("/adoptionCreditRefundable", 0)
    scenario.assertEquals("/adoptionCreditNonRefundable", 0)
    scenario.assertEquals("/qualifiedMortgageInsurancePremiumDeductionTotal", 0)
    scenario.assertEquals("/taxableIncome", 732950)
    scenario.assertOffset("/totalTaxNetRefundableCredits", 222727, -1)
    scenario.assertOffset("/tentativeTaxNetNonRefundableCredits", 192046, -1)
    scenario.assertOffset("/tentativeTaxFromTaxableIncome", 192046, -1)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 276150)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 1384)

    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 692)
    // Manual Pub15 validation - pending multi-year withholding logic
  }

  // Column CQ
  test("QW, overwithheld") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/incomeTotal", 100000)
    scenario.assertEquals("/agi", 100000)
    scenario.assertEquals("/taxableIncome", 66800)
    scenario.assertEquals("/standardOrItemizedDeduction", 33200)
    scenario.assertEquals("/totalRefundableCredits", 10560)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 7507)
    scenario.assertEquals("/totalCtcAndOdc", 6900)
    scenario.assertEquals("/adoptionCreditRefundable", 10560)
    scenario.assertEquals("/adoptionCreditNonRefundable", 607)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 6300)
    scenario.assertEquals("/totalNonRefundableCredits", 7507)
    scenario.assertEquals("/totalTaxNetRefundableCredits", -10560)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 1880)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 1480)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // Column CR
  test("MFJ, multiple incomes") { td =>
    val scenario = td.scenario
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 59096)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 792)

    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 630)

    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4cWithSplitWithholdingStrategy", 900)
  }

  // Column CS
  test("MFJ, multiple incomes, biggest jobs stops") { td =>
    val scenario = td.scenario
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 831, -9)

    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 59096)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 661, -7)

    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_3_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_3_ID}/w4Line4cWithSplitWithholdingStrategy", 944, -10)
  }

  // Column CT
  test("MFJ, multiple jobs, 2 jobs stop") { td =>
    val scenario = td.scenario
    // TODO: Should be 1459
    scenario.assertOffset(s"/jobs/#$JOB_1_ID/w4Line3WithSplitWithholdingStrategy", 2821, -594)
    scenario.assertEquals(s"/jobs/#$JOB_1_ID/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#$JOB_1_ID/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#$JOB_1_ID/w4Line4cWithSplitWithholdingStrategy", 0)

    // TODO: Should be 1160
    scenario.assertOffset(s"/jobs/#$JOB_2_ID/w4Line3WithSplitWithholdingStrategy", 2190, -418)
    scenario.assertEquals(s"/jobs/#$JOB_2_ID/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#$JOB_2_ID/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#$JOB_2_ID/w4Line4cWithSplitWithholdingStrategy", 0)

    // TODO: Should be 765
    scenario.assertOffset(s"/jobs/#$JOB_3_ID/w4Line3WithSplitWithholdingStrategy", 1410, -242)
    scenario.assertEquals(s"/jobs/#$JOB_3_ID/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#$JOB_3_ID/w4Line4bWithSplitWithholdingStrategy", 1700)
    scenario.assertEquals(s"/jobs/#$JOB_3_ID/w4Line4cWithSplitWithholdingStrategy", 0)
  }

  // New 2027 UAT columns
  test("MFJ, SS, salary, gross income check") { td =>
    val scenario = td.scenario
    scenario.assertOffset("/grossIncomeTotal", 240407.14, -0.14)
    scenario.assertEquals("/incomeTotal", 225436)
    scenario.assertEquals("/agi", 225436)
    scenario.assertEquals("/taxableIncome", 183688)
    scenario.assertEquals("/seniorDeduction", 2948)
    scenario.assertEquals("/stateAndLocalTaxDeduction", 10000)
    scenario.assertEquals("/totalDeductionsNetQBI", 41748)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 29494)
    // Sheet is total tax (income + other taxes) minus refundable credits, not net of SS withheld.
    scenario.assertEquals("/totalTax", 29494)
    // Sheet do-nothing is jobs + SS + estimated. Leftover $200.14 is Job 2 last-period WH.
    scenario.assertOffset("/totalWithholdingIfNothingChanged", 22742.86, 200.14)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 33152)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 292, -8)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_2_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertOffset(s"/jobs/#${JOB_2_ID}/w4Line4cWithSplitWithholdingStrategy", 232, -6)
  }

  test("Single, end of year") { td =>
    val scenario = td.scenario
    scenario.assertEquals("/grossIncomeTotal", 58000)
    scenario.assertEquals("/incomeTotal", 55400)
    scenario.assertEquals("/agi", 55400)
    scenario.assertEquals("/taxableIncome", 38800)
    scenario.assertEquals("/standardOrItemizedDeduction", 16600)
    scenario.assertEquals("/tentativeTaxFromTaxableIncome", 4403)
    scenario.assertEquals("/totalTaxNetRefundableCredits", 4403)
    scenario.assertEquals("/totalEndOfYearProjectedWithholding", 3900)
    scenario.assertEquals("/totalCtcAndOdc", 0)
    scenario.assertEquals("/totalRefundableCredits", 0)
    scenario.assertEquals("/additionalMedicareTax", 0)
    scenario.assertEquals("/selfEmploymentTax", 0)
    scenario.assertEquals("/netInvestmentIncomeTax", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line3WithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4aWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4bWithSplitWithholdingStrategy", 0)
    scenario.assertEquals(s"/jobs/#${JOB_1_ID}/w4Line4cWithSplitWithholdingStrategy", 0)
  }
}

/*
 * Extend the scenario object with some convenient assertions.
 * These assertion functions allow us to write tests that plainly state what values we expect for each scenario,
 * while doing the work of comparing those values to the spreadsheet automatically.
 */
extension (scenario: Scenario) {
  /*
   * Verifies that the fact, the spreadsheet value, and a hard-coded dollar amount are all equal.
   */
  def assertEquals(factPath: String, expectedValue: Double): Unit = {
    val fact = scenario.getFact(factPath).asInstanceOf[Dollar]
    val (inputName, inputValue) = scenario.getExpectedSheetValueByFactPath(factPath)
    val sheetInput = Dollar(inputValue)
    if (fact != sheetInput) throw Exception(s"$factPath ($fact) did not match \"$inputName\" ($sheetInput)")
    if (fact != Dollar(expectedValue))
      throw Exception(s"$factPath ($fact) did not match expected value ($expectedValue)")
  }

  /*
   * Verifies that the fact and a hard-coded dollar amount are all equal, and that the spreadsheet value is off by a
   * specific dollar amount.
   */
  def assertOffset(factPath: String, expectedValue: Double, offset: Double): Unit = {
    val dollarOffset = Dollar(offset)
    val fact = scenario.getFact(factPath).asInstanceOf[Dollar]
    val (inputName, inputValue) = scenario.getExpectedSheetValueByFactPath(factPath)
    val sheetInput = Dollar(inputValue)
    if (fact + dollarOffset != sheetInput)
      throw Exception(s"$factPath ($fact) + offset ($dollarOffset) did not match \"$inputName\" ($sheetInput)")
    if (fact != Dollar(expectedValue))
      throw Exception(s"$factPath ($fact) did not match expected value ($expectedValue)")
  }

}
