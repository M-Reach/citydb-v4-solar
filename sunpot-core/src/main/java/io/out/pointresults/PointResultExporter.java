package io.out.pointresults;

import db.DBSchemaName;
import db.SQLReader;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;
import util.Constants;
import util.FilePath;
import util.log.SunPotLogger;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class PointResultExporter implements Constants {
    // private members ----------------------------------------------------------
    private char defaultDelimiter = ';';
    private SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------

    // full table export with gmlids
    public void exportFullTableGMLID(Connection con, String outputfolder)
      throws SQLException, IOException {
        exportFullTableGMLID(con, outputfolder, defaultDelimiter);
    }

    public void exportFullTableGMLID(Connection con, String outputfolder,
                                     char delimiter) throws SQLException, IOException {

        String filename = "pointResultsFullTable.csv";

        CopyManager cm = new CopyManager((BaseConnection) con);
        File file = new File(outputfolder + File.separator + filename);
        spl.info("Writing csv file: " + file.getAbsolutePath());
        FileWriter wr = new FileWriter(file);
        BufferedWriter br = new BufferedWriter(wr);
        String query = SQLReader.readSQLFile(FilePath.COPYOUT_full_gmlid, DBSchemaName.MASTER_SCHEMA_NAME);

        cm.copyOut(makeCopyString(query, delimiter), br);

        br.close();
        wr.close();
        spl.info("Writing csv file: " + file.getAbsolutePath() + " done !");

    }

    // export separate files for every month a yearly aggregates
    public void exportMonthYear(Connection con, String outputfolder)
      throws SQLException, IOException {
        exportMonthYear(con, outputfolder, defaultDelimiter);
    }

    public void exportMonthYear(Connection con, String outputfolder,
                                char delimiter) throws SQLException, IOException {

        // export monthly results
        for (int i = 1; i <= 12; i++) {
            exportMonth(con, i, outputfolder, delimiter);
        }

        // export yearly results
        exportYear(con, outputfolder, delimiter);
    }

    // export yearly aggregates only
    public void exportYear(Connection con, String outputfolder, char delimiter)
      throws SQLException, IOException {

        String filename = "pointResultsYear.csv";

        CopyManager cm = new CopyManager((BaseConnection) con);
        File file = new File(outputfolder + File.separator + filename);
        spl.info("Writing csv file: " + file.getAbsolutePath());
        FileWriter wr = new FileWriter(file);
        BufferedWriter br = new BufferedWriter(wr);
        String query = SQLReader.readSQLFile(FilePath.COPYOUT_year, DBSchemaName.MASTER_SCHEMA_NAME);

        cm.copyOut(makeCopyString(query, delimiter), br);

        br.close();
        wr.close();
        spl.info("Writing csv file: " + file.getAbsolutePath() + " done !");
    }

    public void exportYear(Connection con, String outputfolder)
      throws SQLException, IOException {
        exportYear(con, outputfolder, defaultDelimiter);
    }

    // export monthy files only
    public void exportMonthly(Connection con, String outputfolder)
      throws SQLException, IOException {
        for (int i = 1; i <= 12; i++) {
            exportMonth(con, i, outputfolder, defaultDelimiter);
        }
    }

    public void exportMonthly(Connection con, String outputfolder,
                              char delimiter) throws SQLException, IOException {
        for (int i = 1; i <= 12; i++) {
            exportMonth(con, i, outputfolder, delimiter);
        }
    }

    // private methods ----------------------------------------------------------
    private void exportMonth(Connection con, int month, String outputfolder,
                             char delimiter) throws SQLException, IOException {

        String filename = "pointResultsMonth_" + String.format("%02d", month)
          + ".csv";
        String query = SQLReader.readSQLFile(FilePath.COPYOUT_monthly, DBSchemaName.MASTER_SCHEMA_NAME);

        CopyManager cm = new CopyManager((BaseConnection) con);
        File file = new File(outputfolder + File.separator + filename);
        spl.info("Writing csv file: " + file.getAbsolutePath());
        FileWriter wr = new FileWriter(file);
        BufferedWriter br = new BufferedWriter(wr);
        cm.copyOut("copy (" + query + month + ") to stdin with delimiter '"
          + delimiter + "' CSV HEADER", br);

        br.close();
        wr.close();
        spl.info("Writing csv file: " + file.getAbsolutePath() + " done !");
    }

    private String makeCopyString(String query, char delimiter) {
        return "copy (" + query + ") to stdin with delimiter '" + delimiter
          + "' CSV HEADER";
    }
}
