package com.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLDataException;
import java.sql.SQLException;
import java.util.ArrayList;



public class RoleDAO {
    public static String[] printRoles(){
        ArrayList<String>result = new ArrayList<>();
        String sql = "SELECT * FROM roles";
        String res[] = null;
        try(Connection con = DBConnection.getConnection();PreparedStatement ps = con.prepareStatement(sql)){
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()){
                    result.add(rs.getString("role_name"));
                }
                res = new String[result.size()];
                for (int i = 0; i < result.size(); i++) {
                    res[i] = result.get(i);
                }
            }catch(SQLException e){
                System.out.println("Unable to view roles : " + e.getMessage());
            }
        }catch(SQLException e){
            System.out.println("DB Error: " + e.getMessage());
        }
        return res;
    }
}
