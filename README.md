# 3D Coffin Viewer

This project implements a static website for viewing a set of
annotated 3D models of Ancient Egyptian coffins, as part of
the **Book of the Dead in 3D** project.

The website has a custom 3D viewer embedded in it which lets
you view a 3D model of each coffin from whichever camera
position you wish. In addition to information about the coffin,
annotations on the coffin link to the text, and translations of
the text, that are found on the coffin. You can click on a part
of the coffin to highlight the relevant text, and vice versa.

## How to Run the Site

This project's development tools target MacOS and Linux via
Docker. To build the project on MacOS, see
[doc/BUILDING.md](doc/BUILDING.md).
To build a Docker container that will run the project, see
[doc/DOCKER.md](doc/DOCKER.md).

This project uses command-line tools. If you are unfamiliar
with the MacOS/Linux command line, follow a tutorial like
[Learn Enough Command Line To Be Dangerous](https://www.learnenough.com/command-line-tutorial/basics)
or
[Introduction to the Command-Line Interface](https://tutorial.djangogirls.org/en/intro_to_command_line/)
to get acquainted with basic use.

This project depends on 3D assets which do not come with this repository. Contact the **Book of the Dead in 3D** team for
access or information about these assets.  Copy or link them to
a subdirectory called `assets/` before you build the project.

If you follow the instructions in `doc/BUILDING.md`, the `dist/`
directory will contain everything you need to run and test the
site locally. To test the website out, run this in a Terminal:
`python -m http.server -d dist 8080`. Then point your browser to [http://localhost:8080/](http://localhost:8080/).

If you follow the instructions in `doc/DOCKER.md`, run this to
launch a Docker container running the project:
`docker run -d -p 8080:80 --name 3dViewer botd3d-viewer:latest`.
Then point your browser to
[http://localhost:8080/](http://localhost:8080).

## Contributing to the Project

See
[doc/BUILDING-A-MODEL.md](doc/BUILDING-A-MODEL.md) for information
on how to add a coffin to the collection.

See
[doc/CONTRIBUTING.md](doc/CONTRIBUTING.md) for information on
how to contribute other code and content to the project.
