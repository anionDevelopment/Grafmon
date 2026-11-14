from ScriptCollection.TFCPS.Android.TFCPS_CodeUnitSpecific_Android import TFCPS_CodeUnitSpecific_Android_Functions,TFCPS_CodeUnitSpecific_Android_CLI


def generate_reference():
    tf:TFCPS_CodeUnitSpecific_Android_Functions=TFCPS_CodeUnitSpecific_Android_CLI.parse(__file__)
    # docfx can not extract a class-reference from java-sourcecode, so only the articles of the reference-content are generated.
    tf.generate_reference()


if __name__ == "__main__":
    generate_reference()
