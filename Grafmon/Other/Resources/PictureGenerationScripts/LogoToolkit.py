"""The logo of Grafmon (four bars of a bar-chart with a trend-line above them) and drawing-helpers shared by the
picture-generating scripts in this folder.

The logo is defined once here, so the launcher-icon and the pictures for the store always show the same logo.
Its coordinates are given in the coordinate-system of an adaptive-icon-layer of android, which is 108x108 dp. Only the
circle with a diameter of 66 dp in its center is guaranteed to be visible there (the "safe zone"), so the logo stays
inside it.

It is not called "Generate*.py", so `GenerateAllPictures.py` correctly does not try to run it as a picture-script.

Requires Pillow (`pip install Pillow`).
"""

from PIL import Image, ImageDraw

LAYER_SIZE_IN_DP = 108
# The part of an adaptive-icon-layer which a launcher shows at most (the outer 18 dp on each side are only used for
# effects like parallax).
VISIBLE_AREA_START_IN_DP = 18
VISIBLE_AREA_SIZE_IN_DP = 72

# Medium blue: contrast-ratio 4.5:1 to white and 4.2:1 to the dark-mode-background #121212, so the logo is
# recognizable on a light and on a dark background.
LOGO_COLOR = (33, 113, 240, 255)

_BAR_WIDTH_IN_DP = 8
_BAR_CORNER_RADIUS_IN_DP = 2
_BAR_BOTTOM_IN_DP = 74
# Left edge and top edge of each bar.
_BARS_IN_DP = [(32, 62), (44, 54), (56, 58), (68, 46)]

_TREND_LINE_WIDTH_IN_DP = 3
_TREND_POINT_RADIUS_IN_DP = 3
_TREND_POINT_DISTANCE_ABOVE_BAR_IN_DP = 9

_SUPERSAMPLING_FACTOR = 4


def _trend_points_in_dp() -> list[tuple]:
    return [
        (left + _BAR_WIDTH_IN_DP / 2, top - _TREND_POINT_DISTANCE_ABOVE_BAR_IN_DP)
        for left, top in _BARS_IN_DP
    ]


def draw_logo(image: Image.Image, origin: tuple, pixels_per_dp: float, color: tuple) -> None:
    """Draws the logo into `image`. `origin` is the pixel-position of the point (0 dp, 0 dp) of the coordinate-system
    of the logo, `pixels_per_dp` its scale."""
    draw = ImageDraw.Draw(image)

    def to_pixels(x_in_dp: float, y_in_dp: float) -> tuple:
        return (origin[0] + x_in_dp * pixels_per_dp, origin[1] + y_in_dp * pixels_per_dp)

    for left, top in _BARS_IN_DP:
        draw.rounded_rectangle(
            [to_pixels(left, top), to_pixels(left + _BAR_WIDTH_IN_DP, _BAR_BOTTOM_IN_DP)],
            radius=_BAR_CORNER_RADIUS_IN_DP * pixels_per_dp,
            fill=color,
        )

    trend_points = [to_pixels(x, y) for x, y in _trend_points_in_dp()]
    draw.line(trend_points, fill=color, width=round(_TREND_LINE_WIDTH_IN_DP * pixels_per_dp), joint="curve")
    point_radius = _TREND_POINT_RADIUS_IN_DP * pixels_per_dp
    for x, y in trend_points:
        draw.ellipse([x - point_radius, y - point_radius, x + point_radius, y + point_radius], fill=color)


def render_supersampled(size: tuple, painter) -> Image.Image:
    """Lets `painter(image, scale)` paint on an RGBA-image which is `_SUPERSAMPLING_FACTOR` times larger than `size`
    (`scale` is that factor, every pixel-value of the painter has to be multiplied with it) and scales the result down
    to `size`, which gives smooth edges."""
    image = Image.new("RGBA", (size[0] * _SUPERSAMPLING_FACTOR, size[1] * _SUPERSAMPLING_FACTOR), (0, 0, 0, 0))
    painter(image, _SUPERSAMPLING_FACTOR)
    return image.resize(size, Image.Resampling.LANCZOS)


def lerp_color(first: tuple, second: tuple, ratio: float) -> tuple:
    """The color between `first` and `second`, `ratio` of the way from the first to the second."""
    return tuple(round(first[channel] + (second[channel] - first[channel]) * ratio) for channel in range(3))
