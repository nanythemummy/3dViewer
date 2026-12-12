# Adding a New Model to the 3D Coffin Viewer

The 3D models are the results of photogrammetry, but they have
had special hitboxes added to highlight areas of interest. The
hitboxes are mapped to annotations that describe the
hieroglyphic text, its transliterated text, and its translations
(e.g. into English).

## 1. In Your Photogrammetry Software

1. Export the model as an obj file. 
    * Textures should be jpgs, and we usually break our textures
      into 2-4 seperate files.
    * Try to keep the size down--think about people who have to
      pay for data by the megabyte! Both texture and the number
      of polygons can eat up disk space. A model should maybe be
      30 MB or less, so if yours is too big, try decimating the
      model (fewer polygons), making the textures smaller, or
      making fewer textures.

## 2. In Blender

These instructions use Blender 3.2.2.

1.	Use File->Import to import the desired OBJ file for the model.
2.	Ensure that the model is centered on the world-space origin (0,0,0)
    * Left click object.
    * Click Object->Set Origin->Origin to Geometry.
3.	Orient the object such that the bottom is lined on the XY
   plane.
    * In Blender, use left click to select, `G+[X,Y,Z]` to move,
      and `R+[X,Y,Z]` to rotate and `S+[X,Y,Z]` to scale.
    * If you don’t have a keyboard with a numpad where you can
      use the num keys to control the camera, use Ctrl+Alt+Q for
      Quad View to make this process easier.
4.	Add a pedestal to cover the hole in the bottom of the model
    if it is needed.
    * Objects->Add->Cube, and adjust position to cover hole as
      in step 3.
5.	For each text area or are of interest that should be
    clickable, place a cube over the area and resize and adjust
    it so that it covers the area. This is the area that users
    will click when they want to find out more about an area of
    interest. You should also rename it to reflect what it is
    so that you can easily refer to it in the xml, and so that
    people who read the XML can understand what it refers to.
    * You can model this hitbox and shape it to fit the area,
      but it must overlap the area. Also, keep in mind that it
      should be small quick to load, so don’t make it too
      complicated.
    * Select the hitbox and either use either the “Shading” tab
      at the top to add a new material, or use or the “Material
      Properties” setting on the right side of the screen to add
      a new material to this geometry. You can set the “Base
      Color” under surface to yellow or a desired color. The
      viewer will set the alpha value automatically.
    * Give the new hitbox a name indicating that it is a hitbox,
      that it corresponds to a particular type of point of
      interest (ie. “text”) and what part of a text it
      corresponds to.
        - For example, a hitbox corresponding to an entire
          inscription written in one line would be:
          “hitbox_text_1”, or, if there are multiple single
          line inscriptions independent from each other,
          “hitbox_text_[X where x is the number of the
          inscription]”
        - If an inscription has multiple lines of the same
          inscription and it has been decided to indicate
          these lines as individually clickable items, you
          can also indicate a subset of a longer text, with
          a name indicating a section number as the last
          element. For example, a hitbox with the fourth line
          of a single four-line spell would be
          “hitbox_text_1_4”
        - At this moment, we can technically have areas of
          interest that are not texts, but this feature hasn’t
          really been tested or differentiated visually from
          text items in the UI. If you make one, you should
          give it a name indicating what type of area of
          interest it is, ie “hitbox_vignette_1”.
6. Export the scene as a glTF file.
    * Use file->export->glTF 2.0 to open the export window.
    * In the export window, under the Format dropdown, choose
      “glTF Embedded (*.gltf)”
    * Save the file in the `assets/` directory in your
      3DViewer project, in a subfolder with a descriptive
      name.
 
## 3. In XML

Create a new XML file in `src/`. It should follow the RelaxNG
schema in `tools/schema/page.rng`, which includes model-specific
configuration in `tools/schema/model.rng` and text annotations
described in `tools/schema/text.rng`, which fully document the
tags we support and their meaning.

To create a new model (e.g. Psamtik), create a file for the
page you want to create, e.g. `src/psamtik.xml`.

The new XML file will contain a `page` element with a `model`
and `texts` subelement. For the `model` element, you need to
specify:

* where the `gltf` model is located in the `assets/` repo,
  and where it should be installed in the `dist/` directory.
* which objects in the GLTF file are "hitboxes", and which
  text annotations they map to. These are done with `link`
  elements.

### 3.1. The Text

The `texts` element contains any number of `text` elements.
For the `text` element, you need to decide whether it's a
"simple" text (one fragment of text corresponding to one
hitbox) or a "complex" text spanning multiple text fragments
which are spread across several hitboxes. The `amenirdis`
coffin shows an example of a simple text; the `iwefaa`
coffin has a mix of complex and simple texts.

Either way, for each text (or text fragment) you will specify:

   * `id`: a unique identifier for the text fragment, which
     will be referenced by the model links described above.
   * `descr`: a description of the location of the text
     (`descr`).
   * `himg`: refers to an Scaled Vector Graphics (SVG) image
     that is the Jsesh rendering of the text. You specify
     where the image lives in the `assets/` repo, and where
     you want that image to be installed in the `dist`
     directory.
   * `hi`: a copy of the Jsesh code used to produce the
     hieroglyphs, so that the XML is a complete source of
     truth for the annotations. Doesn't have to be a
     complete `.gly` file; just the line(s) directly used
     to render the hieroglyphs will suffice. Make sure
     you add the attribute `encoding="mdc-jsesh"` for this
     element.
   * **NEW, EXPERIMENTAL:** You may add a _second_ `hi`
     element containing a Unicode hieroglyph
     transcription (from JSesh, select "Copy as Enhanced
     Unicode V12 Text"). There is a special command-line
     option that will use these in lieu of the `himg` tag
     when building the website; see below. Give this
     element the attribute `encoding="unicode"` to
     distinguish it from the JSesh MdC code above.
   * `al`: the Manuel de Codage transliteration of the
     hieroglyphs. This will be converted to Unicode by
     the build process. Give this element the attribute
     `encoding="mdc"`.
   * `tr`: the translation of the text (e.g. into English).
     Use the `xml:lang="en"` attribute to declare which
     language this translation is in. (Support for
     incorporating translations in Arabic and other
     languages is forthcoming.)

Use the existing pages as models for how to create these
elements. If you want a reference, the full XML schema for
our data is located in the `tools/schema/` directory.

### 3.2. Surface Regions (Instead Of Hitboxes)

Instead of naming a hitbox object, a `link` can describe the
clickable area directly, as one or more `region` elements. A
region is an outline drawn on the model's surface, listed as
points in the model's own coordinates:

```xml
<link ref="text1">
  <region depth="0.03">
    <pt>0.12 0.84 -0.03</pt>
    <pt>0.19 0.86 -0.03</pt>
    <pt>0.21 0.71 -0.02</pt>
    <pt>0.15 0.63 -0.02</pt>
  </region>
</link>
```

### 3.3. Generating Hitboxes Via the Annotate Tool

The easiest way to make a region is by using the `annotate`
mode. Build the site, serve it, and open the page with
`?annotate` at the end of its address (e.g.
`http://localhost:8080/amenirdis.html?annotate`). A
panel appears over the model:

1. Choose the text the region is for.
2. Hold Option (Alt) and click around the outline of the
   inscription. Points can go clockwise or counterclockwise.
   A cyan outline previews the region once there are three
   points.
3. To move a point, hold Option (or Ctrl) and drag it. If
   the panel is in the way, click its title to fold it away.
4. An inscription that bends sharply (e.g. along the lid and
   then up the head end) should be drawn as two or more
   regions for the same text, split where it bends; the next
   step will warn you if needed.
5. Click **Finish**. The tool works out which way the region
   faces and how deep it must be by probing the model's
   surface, warns you if it overlaps another text's region, and
   shows the XML to paste into the page's `<model>` element.
   The new region works in the viewer right away (click the
   text's number to see it), until you reload the page.

You can also write regions by hand: hold Option+Shift
(Alt+Shift) while clicking the model, and each click prints a
`<pt>` line in the browser's developer console. List at least
three points, in order around the outline (clockwise or
counterclockwise; both work).

`depth` is how far the surface may curve away from the outline's
corners and still count as part of the region; if a region
misses part of a curved text, increase it. See
[plans/ANNOTATION_PLAN.md](plans/ANNOTATION_PLAN.md) for how
regions work.

### 3.4. Linking Into the Site Index

Add a link to your new XML file in `site.xml` to link it to
the index page.

## 4. Build the Project

To test your model, follow the instructions in
[BUILDING.md](BUILDING.md)
to build a version of the website. If all goes well, there
will now be an HTML file for your coffin, and the necessary
assets and data will be copied and ready to serve--including
the hitboxes you configured!

## 5. Commit Your Work

Assets are not stored in this project; contact the **Book of the
Dead in 3D** staff to incorporate your assets officially into
the project.

The page XML you created, and the modification of `site.xml`,
should both be committed to this repo, and a pull request should
be created in GitHub to incorporate them into the project.
See [CONTRIBUTING.md](CONTRIBUTING.md) for information on how to
do this, or contact the **Book of the Dead in 3D** staff for help.
