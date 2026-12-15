package edu.berkeley._3dcoffins;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import net.sf.saxon.s9api.Destination;
import net.sf.saxon.s9api.Processor;
import net.sf.saxon.s9api.QName;
import net.sf.saxon.s9api.SaxonApiException;
import net.sf.saxon.s9api.Serializer;
import net.sf.saxon.s9api.XdmAtomicValue;
import net.sf.saxon.s9api.XdmValue;
import net.sf.saxon.s9api.Xslt30Transformer;
import net.sf.saxon.s9api.XsltCompiler;
import net.sf.saxon.s9api.XsltExecutable;

/**
 * The main tool for building the site HTML.
 */
public class BuildSite {
    private Config config;
    private Processor saxon;
    private XsltCompiler compiler;
    private Map<File, Xslt30Transformer> transformers;

    public BuildSite(Config config) {
        this.config = config;
        this.saxon = new Processor(false);
        this.compiler = saxon.newXsltCompiler();
        this.transformers = new HashMap<>();
    }

    /**
     * Creates a Saxon API source for the given XML input path.
     */
    private Source makeXmlSource(File path) {
        return new StreamSource(path);
    }

    /**
     * Creates a Saxon API sink for the given HTML output path.
     */
    private Destination makeHtmlSink(File path) {
        Serializer dest = saxon.newSerializer(path);
        dest.setOutputProperty(Serializer.Property.METHOD, "html");
        dest.setOutputProperty(Serializer.Property.INDENT, "yes");
        return dest;
    }

    /**
     * Configure extra parameters to pass to the XSLT template
     * (see <xsl:param> declarations in the XSLT templates).
     */
    private Map<QName, XdmValue> makeParameters() {
        Map<QName, XdmValue> map = new HashMap<>();
        String buildDir = config.builddir.getAbsolutePath();
        String distDir = config.distdir.getAbsolutePath();
        map.put(new QName("srcdir"), new XdmAtomicValue(buildDir));
        map.put(new QName("destdir"), new XdmAtomicValue(distDir));
        map.put(
            new QName("unicodeHieroglyphs"),
            new XdmAtomicValue(config.unicodeHieroglyphs)
        );
        return map;
    }

    /**
     * Create a Saxon API transformer that represents the given stylesheet.
     *
     * @throws SaxonApiException if we could not construct the transformer
     *     (e.g. the stylesheet parsing fails).
     */
    private Xslt30Transformer makeTransformer(File stylesheetPath) throws SaxonApiException {
        Xslt30Transformer transformer = transformers.get(stylesheetPath);
        if (transformer != null) {
            return transformer;
        }

        XsltExecutable stylesheet = compiler.compile(new StreamSource(stylesheetPath));
        transformer = stylesheet.load30();

        Map<QName, XdmValue> stylesheetParams = makeParameters();
        transformer.setStylesheetParameters(stylesheetParams);
        transformers.put(stylesheetPath, transformer);
        return transformer;
    }

    /**
     * Create and execute a Saxon transformation pipeline that converts
     * an XML source to an HTML destination, using the given stylesheet.
     *
     * @throws SaxonApiException if either the pipeline construction or
     *    transformation fails.
     */
    private void transform(File stylesheetPath, File srcPath, File destPath)
        throws SaxonApiException {
        Source src = makeXmlSource(srcPath);
        Destination dest = makeHtmlSink(destPath);
        Xslt30Transformer transformer = makeTransformer(stylesheetPath);
        System.out.printf("INFO: Transforming (%s): %s -> %s\n", stylesheetPath, srcPath, destPath);
        transformer.transform(src, dest);
    }

    private static Map<String, String> getCommandLineParams(String[] args) {
        Map<String, String> params = new HashMap<String, String>();
        for (String arg: args) {
            String[] kvPair = arg.split("=", 2);
            if (kvPair.length == 2) {
                params.put(kvPair[0], kvPair[1]);
            }
        }
        return params;
    }

    static public void main(String[] args) {
        Config config = null;
        try {
            // Static config comes from a config file.
            config = Config.loadFromFile(new File("build_config.xml"));
            // Some config options may be overridden from the command line.
            config.loadFromCommandLine(getCommandLineParams(args));
        } catch (ConfigException e) {
            e.printStackTrace();
            System.exit(1);
        }

        // Generate index.html
        BuildSite build = new BuildSite(config);
        try {
            build.transform(config.site2html, config.buildsitexml, config.distindexhtml);
        } catch (SaxonApiException e) {
            e.printStackTrace();
            System.exit(2);
        }

        // Generate page HTML
        try {
            PageFactory pageFactory = new PageFactory(config);
            List<Page> pages = pageFactory.getSitePages();
            for (Page page : pages) {
                build.transform(config.page2html, page.getSource(), page.getDestination());
            }
        } catch (BuildException e) {
            e.printStackTrace();
            System.exit(3);
        } catch (SaxonApiException e) {
            e.printStackTrace();
            System.exit(4);
        }
    }
}
