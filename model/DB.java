/*
 * Filename : DB.java
 * Programmer : Zaki Adam
 */

package model; // package model/kelas yang mengakses basis data

// import konektor
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DB {
    private String ConAddress = "jdbc:mysql://localhost:3306/tmd_db?user=root&password=";
    private Statement stmt = null;
    private ResultSet rs = null;
    private Connection conn = null;

    public DB() throws Exception, SQLException {
        try {
            // membuat driver MySQL
            Class.forName("com.mysql.jdbc.Driver").newInstance();
            // membuat koneksi MySQL dan basis data
            conn = DriverManager.getConnection(ConAddress);
            conn.setTransactionIsolation(conn.TRANSACTION_READ_UNCOMMITTED);
        } catch (SQLException es) {
            // mengeluarkan pesan error jika koneksi gagal
            throw es;
        }
    }

    public void createQuery(String Query) throws Exception, SQLException {
        /*
         * Method createQuery
         * Mengeksekusi query tanpa mengubah isi data
         * menerima masukan berupa string query
         */
        try {
            stmt = conn.createStatement();
            // eksekusi query
            rs = stmt.executeQuery(Query);
            if (stmt.execute(Query)) {
                // ambil hasil query
                rs = stmt.getResultSet();
            }
        } catch (SQLException es) {
            // eksepsi jika query gagal dieksekusi
            throw es;
        }
    }

    public void createUpdate(String Query) throws Exception, SQLException {
        /*
         * method createQuery
         * Mengeksekusi query yang mengubah isi data (insert, update, delete)
         * menerima masukan berupa string query
         */
        try {
            stmt = conn.createStatement();
            // eksekusi query
            int hasil = stmt.executeUpdate(Query);
        } catch (SQLException es) {
            // eksepsi jika query gagal dieksekusi
            throw es;
        }
    }

    public ResultSet getResult() throws Exception {
        /*
         * Method getResult
         * Memberikan hasil query
         */
        ResultSet Temp = null;
        try {
            return rs;
        } catch (Exception es) {
            // eksepsi jika hasil tidak dapat dikembalikan
            return Temp;
        }
    }

    public void closeResult() throws SQLException, Exception {
        /*
         * Method closeResult
         * Menutup hubungan koneksi dari eksekusi query
         */
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException sqlEx) {
                rs = null;
                throw sqlEx;
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException sqlEx) {
                stmt = null;
                throw sqlEx;
            }
        }
    }

    public void closeConnection() throws SQLException, Exception {
        /*
         * Method closeConnection
         * menutup hubungan dengan MySQL dan basis data
         */
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException sqlEx) {
                conn = null;
            }
        }
    }
}
