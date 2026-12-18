package com.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class GetCountDAO {
    public static int getCount(String tblName){
        String selectSQL = "SELECT * FROM ?";
        int count = 0;
        try(Connection con = DBConnection.getConnection();PreparedStatement ps = con.prepareStatement(selectSQL);){
            ps.setString(1, tblName);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                count++;
            }
        }catch(Exception e){
            System.out.println("Error : " + e.getMessage());
        }
        return count;
    }
}
