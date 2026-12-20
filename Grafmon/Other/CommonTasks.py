from ScriptCollection.GeneralUtilities import GeneralUtilities
from ScriptCollection.TFCPS.Android.TFCPS_CodeUnitSpecific_Android import TFCPS_CodeUnitSpecific_Android_Functions,TFCPS_CodeUnitSpecific_Android_CLI


def common_tasks():
    tf:TFCPS_CodeUnitSpecific_Android_Functions=TFCPS_CodeUnitSpecific_Android_CLI.parse(__file__)
    tf.do_common_tasks(tf.get_version_of_project())#codeunit-version should always be the same as project-version
    tf.organize_translations(GeneralUtilities.get_common_supported_ui_languages_for_android(True))


if __name__ == "__main__":
    common_tasks()
