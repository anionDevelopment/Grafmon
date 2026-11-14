from ScriptCollection.TFCPS.Android.TFCPS_CodeUnitSpecific_Android import TFCPS_CodeUnitSpecific_Android_Functions,TFCPS_CodeUnitSpecific_Android_CLI


def run_testcases():
    tf:TFCPS_CodeUnitSpecific_Android_Functions=TFCPS_CodeUnitSpecific_Android_CLI.parse(__file__)
    tf.run_testcases()
    # The screenshots are only compared against the baselines in this separate run (see
    # TFCPS_CodeUnitSpecific_Android_Functions.run_visual_regression_tests), the run above only starts the pages.
    tf.run_visual_regression_tests(False)


if __name__ == "__main__":
    run_testcases()
