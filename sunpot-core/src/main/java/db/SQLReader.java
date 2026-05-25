package db;

import org.citydb.api.log.LogLevel;
import util.FilePath;
import util.log.SunPotLogger;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/**
 * Reads an file with arbitrary SQL content and strips single line comments,
 * multi line comments, tab , cr and lf from it. A pure SQL String is returned.
 */
public class SQLReader {

    private static SunPotLogger spl = SunPotLogger.getInstance();
    private static final String schemaNamePalceholder = "\\$\\$\\$SCHEMA\\$\\$\\$";

    // TODO implement logic to ignore 1st match. ==> textblocks are left untouched

    // Original regex
    // private static String patternsql =
    // "('(''|[^'])*')|[\\t\\r\\n]|(--[^\\r\\n]*)|(/\\*[\\w\\W]*?(?=\\*/)\\*/)";

    // private static members ---------------------------------------------------
    private static final String patternsql = "[\\t\\r\\n]|(--[^\\r\\n]*)|(/\\*[\\w\\W]*?(?=\\*/)\\*/)";
    // private static String patternsql2 =
    // "('(''|[^'])*')|[\\t\\r\\n]|(--[^\\r\\n]*)|(/\\*[\\w\\W]*?(?=\\*/)\\*/)";

    // public static methods ----------------------------------------------------

    // /**
    // * 'DONT USE ME I DONT WORK RIGHT NOW
    // *
    // * @param file
    // * @return
    // */
    // public static String readSQLFile2( File file ) {
    //
    // String str = readFile( file );
    // String out = str;
    //
    // Pattern pattern = Pattern.compile( patternsql2,
    // Pattern.CASE_INSENSITIVE | Pattern.MULTILINE );
    //
    // Matcher matcher = pattern.matcher( str );
    // int j = 0;
    // while ( matcher.find() ) {
    // for ( int i = 1; i <= ( j = matcher.groupCount() ); i++ ) {
    // if ( matcher.group( i ) != null ) {
    // if ( i > 1 ) {
    // out = out.replace( matcher.group( i ), " " );
    // }
    // }
    // }
    // }
    // return out;
    // }

    // if ( !matcher.group( i ).startsWith( "'" )
    // && !matcher.group( i ).endsWith( "'" ) ) {
    // out = out.replace( matcher.group( i ), " " );
    // }

    /**
     * Reads a *.sql file and returns a pure one line SQL <code>String</code>
     *
     * @param filepath     // * path to the *.sql file
     * @param dbschemaname DB schema name
     * @return one line pure SQL (e.g. comments removed) <code>String</code> or
     * <code>null</code>.
     */
    public static String readSQLFile(String filepath, String dbschemaname) {
        String str = null;
        try {
            str = inputStreamToString(filePathToInputStream(filepath));
        } catch (FileNotFoundException ex) {
            spl.log(LogLevel.WARN, "Cannot read sql file", ex);
            System.exit(1);
        }
        return getPureSQLString(str, dbschemaname);
    }

    /**
     * Reads a *.sql file and returns a pure one line SQL <code>String</code>
     *
     * @param filepath     <code>FilePath</code> enum entry to retrieve the sql string from.
     * @param dbschemaname DB schema name
     * @return one line pure SQL (e.g. comments removed) <code>String</code> or
     * <code>null</code>.
     */
    public static String readSQLFile(FilePath filepath, String dbschemaname) {
        return readSQLFile(filepath.getPath(), dbschemaname);
    }

    /**
     * Converts an InputStream to a String
     *
     * @param is the <code>InputStream</code>
     * @return <code>null</code>, if the InputStream is null
     */
    public static String inputStreamToString(InputStream is) {
        // InputStream is = ClassLoader.getSystemResourceAsStream( filepath );
        if (is != null) {
            Scanner scn = new Scanner(is);
            StringBuilder stb = new StringBuilder();
            while (scn.hasNextLine()) {
                stb.append(scn.nextLine()).append("\n");
            }
            scn.close();
            return stb.toString();
        } else {
            return null;
        }
    }

    /**
     * Converts an InputStream to a String
     *
     * @param is      the <code>InputStream</code>
     * @param charset CharSet of the <code>InputStream</code> e.g. "UTF-8"
     * @return <code>null</code>, if the InputStream is null
     */
    public static String inputStreamToString(InputStream is, String charset) {

        if (is != null) {
            Scanner scn = new Scanner(is, charset);
            StringBuilder stb = new StringBuilder();
            while (scn.hasNextLine()) {
                stb.append(scn.nextLine()).append("\n");
            }
            scn.close();
            return stb.toString();
        } else {
            return null;
        }
    }

    // private static methods ---------------------------------------------------
    private static InputStream filePathToInputStream(String filepath)
      throws FileNotFoundException {
        InputStream is = SQLReader.class.getClassLoader().getResourceAsStream(filepath);
        if (is == null)
            throw new FileNotFoundException(
              "The file " + filepath + " was not found!");
        return is;
    }

    // private static String readFile( File file ) {
    // BufferedReader reader = null;
    // try {
    // reader = new BufferedReader( new FileReader( file ) );
    // } catch ( FileNotFoundException e ) {
    // spl.log( LogLevel.WARN, "Cannot read file", e );
    // }
    //
    // // read text file to string
    // StringBuffer stb = new StringBuffer();
    // String line = null;
    // try {
    // while ( ( line = reader.readLine() ) != null ) {
    // stb.append( line + "\n" );
    // }
    // reader.close();
    // } catch ( IOException e ) {
    // spl.log( LogLevel.WARN, "Cannot read file", e );
    // }
    // return stb.toString();
    // }

    /**
     * Removes SQL comments, tabs, multiple spaces from string. And substitutes the schemaNamePlaceholder with the
     * schemanaem given.
     *
     * @param str          Input String
     * @param dbschemaname DB schema name
     * @return pure SQL String, one line
     */
    private static String getPureSQLString(String str, String dbschemaname) {

        // TODO "\\s+" removes spaces from text parts as well, fix that
        // "'([^']|'')*'|[ ]{2,}"
        return str.replaceAll(patternsql, " ")
          .replaceAll(schemaNamePalceholder, dbschemaname)
          .replaceAll("\\s+", " ").trim();
    }
}
