import os
import subprocess
import sys
from ScriptCollection.GeneralUtilities import GeneralUtilities
from ScriptCollection.ScriptCollectionCore import ScriptCollectionCore
from ScriptCollection.OCIImages.OCIImageManager import OCIImageManager
from ScriptCollection.TFCPS.TFCPS_Generic import TFCPS_Generic_CLI, TFCPS_Generic_Functions

# The script which generates every picture that shows the logo of Grafmon (the launcher-icon and the graphics of the
# store-listings), relative to the repository. The logo itself is defined in "LogoToolkit.py" next to it.
PICTURE_GENERATION_SCRIPT = "Grafmon/Other/Resources/PictureGenerationScripts/GenerateAllPictures.py"
# The argument which makes this script only generate the logo. It is used for the call of this script inside the container,
# see generate_logo_in_container.
GENERATE_LOGO_ARGUMENT = "--generatelogo"


def generate_logo(repository_folder: str) -> None:
    """Generates the pictures which show the logo of the product by running PICTURE_GENERATION_SCRIPT. The result only
    depends on the picture-generation-scripts, so running this again writes the same files. The scripts require pillow, so
    this function has to run inside the container, see generate_logo_in_container."""
    picture_generation_script = os.path.join(repository_folder, *PICTURE_GENERATION_SCRIPT.split("/"))
    subprocess.run([sys.executable, os.path.basename(picture_generation_script)], cwd=os.path.dirname(picture_generation_script), check=True)


def run_python_script_with_pillow_in_container(sc: ScriptCollectionCore, oci_image_manager: OCIImageManager, repository_folder: str, python_script_file: str, script_arguments: list[str]) -> None:
    """Runs a python-script of the repository, which requires pillow, inside a container of the SCBuilder-image, which
    provides python and pillow. The whole repository is available inside the container, so the script can read and write
    every file of it; the working-directory is the folder of the script.

    The bytes of a raster-graphic which pillow writes depend on the version of pillow and of its compression-libraries.
    These versions differ between machines, but they are fixed by the tag of the image (see "SCBuilder" in
    '<repository>/.ScriptCollection/OCIImages/ImageDefinition.csv'), so a script which runs through this function writes
    the same bytes on every machine.

    This function does not depend on the product, so it can be used unchanged in every repository which implements the
    common project structure using ScriptCollection and declares the image "SCBuilder"."""
    relative_script_file: str = os.path.relpath(python_script_file, repository_folder).replace(os.sep, "/")
    GeneralUtilities.assert_condition(not relative_script_file.startswith(".."), f"The script '{python_script_file}' is not located inside the repository '{repository_folder}'.")
    image: str = oci_image_manager.get_registry_address_for_image_with_default_tag(repository_folder, "SCBuilder")
    image_address, image_tag = ScriptCollectionCore.split_image_address_and_tag(image)
    # The image is pulled explicitly because docker writes the progress of an implicit download to std-err, which would be
    # logged as an error although nothing failed.
    sc.docker_pull(image_address, image_tag)
    if sc.is_running_in_container():
        # The docker-socket of a build-container belongs to the daemon of the host, which would resolve a bind-mount on the
        # host, where the paths of this process do not exist. The volumes of this container are shared with the started
        # sibling-container instead, so the repository has exactly the path there which this process uses.
        mount_arguments: list[str] = ["--volumes-from", sc.get_own_container_id()]
        repository_folder_in_container: str = repository_folder.replace(os.sep, "/").rstrip("/")
    else:
        repository_folder_in_container = "/Workspace/Repository"
        mount_arguments = ["--volume", f"{repository_folder}:{repository_folder_in_container}"]
    # The generated files have to belong to the user who runs the build. On windows there is no such ownership.
    user_arguments: list[str] = []
    if not GeneralUtilities.current_system_is_windows():
        user_arguments = ["--user", f"{os.getuid()}:{os.getgid()}"]  # pylint: disable=no-member
    script_file_in_container: str = f"{repository_folder_in_container}/{relative_script_file}"
    sc.run_program_argsasarray("docker", ["run", "--rm"] + mount_arguments + user_arguments + ["--workdir", os.path.dirname(script_file_in_container), image, "python3", script_file_in_container] + script_arguments)


def generate_logo_in_container(t: TFCPS_Generic_Functions) -> None:
    """Generates the logo by running this script with GENERATE_LOGO_ARGUMENT inside a container, so that the generated files
    are identical on every machine."""
    run_python_script_with_pillow_in_container(t.sc, t.tfcps_Tools_General.oci_image_manager, t.repository_folder, os.path.abspath(__file__), [GENERATE_LOGO_ARGUMENT])


def prepare_build_codeunits():
    t: TFCPS_Generic_Functions = TFCPS_Generic_CLI().parse(__file__)
    t.tfcps_Tools_General.generate_tasksfile_from_workspace_file(t.repository_folder)
    t.tfcps_Tools_General.generate_codeunits_overview_diagram(t.repository_folder)
    generate_logo_in_container(t)


if __name__ == "__main__":
    if sys.argv[1:] == [GENERATE_LOGO_ARGUMENT]:
        # this script is located in "<repository>/Other/Scripts".
        generate_logo(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
    else:
        prepare_build_codeunits()
