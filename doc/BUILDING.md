# How to Build the 3D Coffin Viewer

## Requirements

This project was developed on MacOS, and should generally
support UNIX-compatible systems. Henceforth, in this
document, we'll assume you're using MacOS, and are
familiar with the comamnd line. See `README.md` for
pointers.

For MacOS, [Homebrew](https://brew.sh), a popular
command-line tool installer and manager, is highly
recommended to install most of the requirements below.

You must have:

* The **Python 3** programming language and interpreter.
  There are two convenient ways to install this:
   * Via Homebrew: `brew install python3`
   * Via the standard [Python 3 distribution for MacOS](https://www.python.org/downloads/)
* A suitable **Java Development Kit (JDK)**, version 8 or
  later. Again, two ways to install:
   * Via homebrew: `brew install java` (installs OpenJDK)
   * Via the standard [Oracle JDK SE distribution for MacOS](https://www.oracle.com/technetwork/java/javase/downloads/jdk13-downloads-5672538.html).
     Oracle provides a number of professional options for downloads, but the free(est) edition (Standard Edition, aka SE) will do.
* **XML Starlet**, a suite of open-source tools for XML validation
  and hacking. Install via Homebrew: `brew install xmlstarlet`.

## Setup

### Python

We use Python as our primary build tool.

Currently, we have no Python library dependencies, but we may
need to add them later. Even if it's not immediately necessary,
it is still a best Python practice to create a "virtualenv" that
will keep your project's Python dependencies separate from other
projects, so that they can't conflict with each other.

There are many ways to set up a virtualenv in Python, but here's
how we do it. From the top of this repo, run the following:
`python3 -m venv venv`. (If you want to use a specific version
of Python or your preferred Python is installed in a nonstandard
location, replace `python3` with the full path to the Python
executable you wish to use.)

This command will create a directory `venv/` in your repo, which
is your virtualenv. Inside that directory is a reference to the
specific version of Python you used to create the virtualenv.
Libraries you install while the virtualenv is active will also
be saved in this directory. But do not check this directory
into source control – it's specific to your system. (We've
configured Git to ignore it.)

You then need to "activate" the virtual environment to use it.
To do so, again from the top of this repo, run the following:
`source venv/bin/activate`. Note the `(venv) ` text next to your
prompt to alert you that your virtualenv is active.

When a virtualenv is active, running `python` will always run
the specific version of Python referenced by the virtualenv,
and all Python packages will be installed inside your `venv/`
directory, local to your project. When the virtualenv is _not_ active, `python` will run your default system-installed version
of Python (probably not the one we want!), and you'll only
have access to system-wide installed Python libraries.

When you are done using a virtualenv, either run `deactivate`
from the same terminal window to stop using it, or close the
terminal window. Each time you open up a new terminal window,
you will need to activate the virtualenv before you can work
with the project.

### Assets

We manage our 3D models and hieroglyphic source material in a
separate repo from this project. You will have the easiest
time if you place the assets repo _inside_ this repo's top-
level directory. You can place it elsewhere if you wish, but
in that case you will need to configure the build to tell it
where to find the assets.

There are also a set of static "assets" inside this repo that
are specifically for use by this website – CSS, web fonts,
and JavaScript. When you build the project, they will be
installed along with any needed assets from the `assets/`
directory. When you edit CSS or add other static assets that
belong to the project, you should save the files in the
`static/` directory. Third-party code should generally go
in the `vendor/` directory.

When you're ready to build, your setup should look something
like this:

```
- <SOME_DIR> 
    - 3dViewer
        - this README
        - assets/
          - <coffin_name>/
              - <coffin_name>.gltf
              - texts/
                  - <coffin_name>.gly
                  - text1.svg
                  - text2.svg
                  - etc.
        - etc.
        - src/
            - main.js
            - site.xml
            - <coffin_name>.xml
            - etc.
        - static/
            - 1st-party CSS, JavaScript, misc. images
        - tools/
            - build tools, XML schemas, and such
        - vendor/
            - 3rd party code, fonts, etc.
        - venv/
            - your virtualenv
```

## Building the site

From the top of this repo, make sure that your virtualenv is
active, and run:

`python build.py`

If all goes well, this will create a `dist/` directory with
the resulting HTML files, as well as all the other files
needed to run the website.

To test the website out: `python -m http.server -d dist 8080`.
Then point your browser to
[http://localhost:8080/](http://localhost:8080/).

## Adding a model and annotations

See [BUILDING-A-MODEL.md](BUILDING-A-MODEL.md) for instructions
on how to add a model and annotations to the website. This will
guide you through preparing the 3D model file, as well as the
XML describing the page, annotations, and links between the
annotations and the relevant regions on the coffin.
  
## Tips

   * You can run the build script directly instead of as an
     argument to `python`. To do so: `./build.py`. If MacOS
     complains with "Permission denied" when you try to run
     the build script this way, try telling MacOS that it's
     an executable: `chmod +x build.py`.
   * The build script has a bunch of options if your system is
     configured differently from ours. Use
     `python build.py --help` to see them.
   * In particular, you can run `python build.py -v` to get a
     detailed log of what the build tool is doing.
   * The schema validation can be quite slow! To bypass it,
     run `python build.py --no-val`. However, be prepared
     for mysterious errors if your XML coding is incorrect.
   * When in doubt, look at how existing pages are coded, and
     build up your page bit by bit, so that errors can be
     caught and corrected quickly.
   * For now, we don't support live reload. So, every time you
     make a change and rerun the build, you'll need to reload
     the browser to see it.

## Docker

We are experimenting with an alternate development setup that
uses Docker. If you want to try it out, you can skip the
Requirements and Setup above, and just see
[DOCKER.md](DOCKER.md) for details.

## The Build JAR

As an advanced topic, we now use a Java build tool to
consolidate all of our XSLT processing into one Java execution.
See [BUILD-JAR.md](BUILD-JAR.md) for details on how to update
the tool.
