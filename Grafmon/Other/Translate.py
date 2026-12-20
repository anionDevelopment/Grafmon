from ScriptCollection.TFCPS.Android.TFCPS_CodeUnitSpecific_Android import TFCPS_CodeUnitSpecific_Android_Functions, TFCPS_CodeUnitSpecific_Android_CLI


def translate():
    tf: TFCPS_CodeUnitSpecific_Android_Functions = TFCPS_CodeUnitSpecific_Android_CLI.parse(__file__)
    tf.translate_safe()


if __name__ == "__main__":
    translate()
