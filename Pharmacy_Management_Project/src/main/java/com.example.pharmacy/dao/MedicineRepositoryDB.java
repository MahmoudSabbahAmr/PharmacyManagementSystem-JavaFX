package com.example.pharmacy.dao;


import com.example.pharmacy.model.Medicine;
import com.example.pharmacy.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineRepositoryDB {
   //findall
    public static List<Medicine> findAll() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicine";

        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Medicine(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
   //add
    public static void add(Medicine m) {
        String sql = "INSERT INTO medicine (name, category, price, quantity) VALUES (?,?,?,?)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getName());
            ps.setString(2, m.getCategory());
            ps.setDouble(3, m.getPrice());
            ps.setInt(4, m.getQuantity());
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
  //delete
    public static void delete(int id) {
        String sql = "DELETE FROM medicine WHERE id = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();

            System.out.println("rows affected = " + rows);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
   //Update
    public static void update(Medicine m) {
        String sql = "UPDATE medicine SET name=?, category=?, price=?, quantity=? WHERE id=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getName());
            ps.setString(2, m.getCategory());
            ps.setDouble(3, m.getPrice());
            ps.setInt(4, m.getQuantity());
            ps.setInt(5, m.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }



}