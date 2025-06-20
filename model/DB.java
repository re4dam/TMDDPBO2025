
/*
 * Saya Zaki Adam dengan NIM 2304934 mengerjakan Tugas Masa Depan Desain dan Pemrograman Berorientasi Objek C2 
 * untuk keberkahan-Nya maka dari itu tidak melakukan kecurangan seperti yang telah dispesifikasikan.
 * Aamiin.
 */
package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

/**
 * Kelas DB bertanggung jawab untuk mengelola koneksi dan operasi database.
 * Ini menyediakan metode untuk membuat kueri, memperbarui data, dan mengelola
 * sumber daya koneksi.
 */
public class DB {
    // Alamat koneksi ke database MySQL.
    private String ConAddress = "jdbc:mysql://localhost:3306/tmd_db?user=root&password=";
    // Objek Statement untuk mengeksekusi kueri SQL.
    private Statement stmt = null;
    // Objek ResultSet untuk menampung hasil dari kueri SQL.
    private ResultSet rs = null;
    // Objek Connection untuk koneksi ke database.
    private Connection conn = null;

    /**
     * Konstruktor untuk kelas DB.
     * Menginisialisasi driver MySQL dan membuat koneksi ke database.
     *
     * @throws Exception    jika terjadi kesalahan umum.
     * @throws SQLException jika terjadi kesalahan akses database.
     */
    public DB() throws Exception, SQLException {
        try {
            // Memuat dan mendaftarkan driver JDBC MySQL.
            Class.forName("com.mysql.jdbc.Driver").newInstance();
            // Membuat koneksi ke database menggunakan alamat koneksi.
            conn = DriverManager.getConnection(ConAddress);
            // Mengatur tingkat isolasi transaksi untuk membaca data yang belum di-commit.
            conn.setTransactionIsolation(conn.TRANSACTION_READ_UNCOMMITTED);
        } catch (SQLException es) {
            // Melemparkan kembali SQLException jika koneksi gagal.
            throw es;
        }
    }

    /**
     * Mengeksekusi kueri SQL SELECT.
     *
     * @param Query String kueri SQL yang akan dieksekusi.
     * @throws Exception    jika terjadi kesalahan umum.
     * @throws SQLException jika terjadi kesalahan saat eksekusi kueri.
     */
    public void createQuery(String Query) throws Exception, SQLException {
        try {
            stmt = conn.createStatement();
            // Mengeksekusi kueri dan menyimpan hasilnya di ResultSet.
            rs = stmt.executeQuery(Query);
            if (stmt.execute(Query)) {
                rs = stmt.getResultSet();
            }
        } catch (SQLException es) {
            // Melemparkan kembali SQLException jika kueri gagal.
            throw es;
        }
    }

    /**
     * Mengeksekusi kueri SQL INSERT, UPDATE, atau DELETE.
     *
     * @param Query String kueri SQL yang akan dieksekusi.
     * @throws Exception    jika terjadi kesalahan umum.
     * @throws SQLException jika terjadi kesalahan saat eksekusi kueri.
     */
    public void createUpdate(String Query) throws Exception, SQLException {
        try {
            stmt = conn.createStatement();
            // Mengeksekusi kueri pembaruan.
            int hasil = stmt.executeUpdate(Query);
        } catch (SQLException es) {
            // Melemparkan kembali SQLException jika kueri gagal.
            throw es;
        }
    }

    /**
     * Mengembalikan hasil dari kueri SELECT.
     *
     * @return ResultSet yang berisi data hasil kueri.
     * @throws Exception jika terjadi kesalahan saat mengambil hasil.
     */
    public ResultSet getResult() throws Exception {
        ResultSet Temp = null;
        try {
            return rs;
        } catch (Exception es) {
            return Temp;
        }
    }

    /**
     * Menutup ResultSet dan Statement setelah digunakan.
     *
     * @throws SQLException jika terjadi kesalahan saat menutup sumber daya.
     * @throws Exception    jika terjadi kesalahan umum.
     */
    public void closeResult() throws SQLException, Exception {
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

    /**
     * Menutup koneksi database.
     *
     * @throws SQLException jika terjadi kesalahan saat menutup koneksi.
     * @throws Exception    jika terjadi kesalahan umum.
     */
    public void closeConnection() throws SQLException, Exception {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException sqlEx) {
                conn = null;
            }
        }
    }
}
