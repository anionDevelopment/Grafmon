from ScriptCollection.TFCPS.Android.TFCPS_CodeUnitSpecific_Android import TFCPS_CodeUnitSpecific_Android_Functions,TFCPS_CodeUnitSpecific_Android_CLI


def run_testcases():
    tf:TFCPS_CodeUnitSpecific_Android_Functions=TFCPS_CodeUnitSpecific_Android_CLI.parse(__file__)
    tf.run_testcases()


if __name__ == "__main__":
    run_testcases()
