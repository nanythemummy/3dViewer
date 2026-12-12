# buildSite tool and JAR

We have a Java tool called `buildSite` that does all the XSLT
processing for the site (i.e. `site2html` and `page2html`) in
one shot, wrapping the Saxon Java tool so that we don't have
to run it in many separate Java invocations.

`buildSite` is checked in at `tools/buildSite-{VERSION}.jar`
(where the specific version is identified in `build_config.xml`)
so you don't generally need to worry about building this tool.
`build.py` takes care of invoking it for you.

The source for the tool is in `tools/java`, and the main class
is implemented at
`tools/java/edu/berkeley/_3dcoffins/BuildSite.java`.

## When to rebuild the JAR

If you need to change what is transformed or which stylesheets
need to be used, you will need to update this program and the
JAR for builds to be updated.

This jar depends on vendored dependencies in the `vendor/`
directory (see `tools/java/META-INF/MANIFEST.MF` for details).
If you upgrade those depdencncies, you may need to rebuild
the JAR. If you move those dependencies, you will definitely
need to rebuild the JAR.

The tool uses `build_config.xml` to figure out where things in
the project are located. You can probably change values in that
file without rebuilding the JAR. But if you need to introduce
new configuration or rename configuration element tags in that
file, you may need to update this program and the JAR.

## How to rebuild the JAR

A Python script called `build_jar.py` rebuilds the JAR on
demand. `build_jar.py` deposits the built JAR in
`build/tools/buildSite-{VERSION}.jar`, where `VERSION` is taken
from `build_config.xml` (see below).

**Important:** you must copy this JAR file to `tools/` to test
it, and check it in if it works!

It's good to bump the version of the JAR when you change the
tool. Do this by updating config in `build_config.xml` (there
are two values to update: one for where `build_jar.py`
should write its output, and one for where `build.py` should
point to). Then run `build_jar.py`, copy the newly-versioned
JAR from `build/tools/` to `tools/`, run `build.py` to test
it, and check in the new JAR if it works! You can then remove
the old version of the JAR from `tools/`.
