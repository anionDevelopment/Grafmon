from ScriptCollection.TFCPS.Android.TFCPS_CodeUnitSpecific_Android import TFCPS_CodeUnitSpecific_Android_Functions,TFCPS_CodeUnitSpecific_Android_CLI


def update_dependencies():
    tf:TFCPS_CodeUnitSpecific_Android_Functions=TFCPS_CodeUnitSpecific_Android_CLI.parse(__file__)
    tf.update_dependencies()


if __name__ == "__main__":
    update_dependencies()
