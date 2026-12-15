import logging
import os
import subprocess

from .config import Config

log = logging.getLogger(__name__)


class XMLToolbox:
    """An interface to external tools doing XML validation and XSL transformations."""

    def __init__(self, config: Config):
        self.verbose = config.verbose
        self.stylesheetdir = config.stylesheetdir
        self.verbose = config.verbose
        self.unicodeHieroglyphs = config.unicodeHieroglyphs
        self.java = config.javapath
        self.saxon = config.saxonjarpath
        self.xmlstarlet = config.xmlstarletpath
        self.buildsite = config.buildsitejarpath

    def transformSite(self):
        """Use a Java tool to transform all the site and page XML to HTML.

        We're using a custom-built Java tool to run all of the XSLT processing
        in one shot, which gives us WAY better performance than if we
        ran them through the Saxon CLI, one Java execution per page.
        """
        cmd = [self.java, '-jar', self.buildsite]
        if self.unicodeHieroglyphs:
            cmd.append('unicodeHieroglyphs=true')
        subprocess.run(cmd, check=True)

    def validateSchema(self, schema, target):
        """Use XML Schema to validate an XML file.

        We use XML Starlet for this, as Saxon only includes schema validation with
        the paid version of their tool.
        """
        log.debug('Validating XML against schema %s: %s', schema, target)
        subprocess.run([self.xmlstarlet, 'val', '-q', '-e', '-s', schema, target], check=True)

    def validateNGSchema(self, schema, target):
        """Use a RelaxNG schema to validate an XML file against its schema.

        We use XML Starlet for this.
        """
        log.debug('Validating XML against schema %s: %s', schema, target)
        subprocess.run([self.xmlstarlet, 'val', '-q', '-e', '-r', schema, target], check=True)

    def validate(self, target):
        """Check an XML file for well-formedness.

        We use XML Starlet for this for convenience.
        """
        log.debug('Validating well-formed XML: %s', target)
        subprocess.run([self.xmlstarlet, 'val', '-q', '-e', target], check=True)
