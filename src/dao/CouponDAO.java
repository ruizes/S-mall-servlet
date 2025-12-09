package dao;

import bean.Coupon;
import util.DBUtil;
import util.DateUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CouponDAO {
    public int getTotal() {
        int total = 0;
        try (Connection c = DBUtil.getConnection();
             Statement s = c.createStatement()) {
            String sql = "select count(*) from coupon where deleteAt is null";
            ResultSet rs = s.executeQuery(sql);
            if(rs.next()){
                total = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }
    
    public void add(Coupon bean){
        String sql = "insert into coupon (`name`,`type`,`threshold`,`value`,`startTime`,`endTime`,`minUseAmount`,`can叠加`) values (?,?,?,?,?,?,?,?)";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,bean.getName());
            ps.setString(2, bean.getType());
            ps.setBigDecimal(3, bean.getThreshold());
            ps.setBigDecimal(4, bean.getValue());
            ps.setTimestamp(5, DateUtil.d2t(bean.getStartTime()));
            ps.setTimestamp(6, DateUtil.d2t(bean.getEndTime()));
            ps.setBigDecimal(7, bean.getMinUseAmount());
            ps.setBoolean(8, bean.isCan叠加());
            ps.execute();
            ResultSet rs = ps.getGeneratedKeys();
            if(rs.next()){
                int id = rs.getInt(1);
                bean.setId(id);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
    }
    
    public void update(Coupon bean){
        String sql = "update coupon set name = ? , type = ?, threshold=?, value=?, startTime=?, endTime=?, minUseAmount=?, can叠加=? where deleteAt is null and id = ?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1,bean.getName());
            ps.setString(2, bean.getType());
            ps.setBigDecimal(3, bean.getThreshold());
            ps.setBigDecimal(4, bean.getValue());
            ps.setTimestamp(5, DateUtil.d2t(bean.getStartTime()));
            ps.setTimestamp(6, DateUtil.d2t(bean.getEndTime()));
            ps.setBigDecimal(7, bean.getMinUseAmount());
            ps.setBoolean(8, bean.isCan叠加());
            ps.setInt(9,bean.getId());
            ps.execute();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public void delete(int id){
        String sql = "update coupon set deleteAt = ? where deleteAt is null and id = ?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setTimestamp(1, DateUtil.nowTimestamp());
            ps.setInt(2,id);
            ps.execute();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public List<Coupon> list(int start , int count){
        List<Coupon> beans = new ArrayList<>();
        String sql = "select * from coupon where deleteAt is null limit ?,?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setInt(1,start);
            ps.setInt(2,count);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                Coupon bean = new Coupon();
                bean.setId(rs.getInt("id"));
                bean.setName(rs.getString("name"));
                bean.setType(rs.getString("type"));
                bean.setThreshold(rs.getBigDecimal("threshold"));
                bean.setValue(rs.getBigDecimal("value"));
                bean.setStartTime(rs.getTimestamp("startTime"));
                bean.setEndTime(rs.getTimestamp("endTime"));
                bean.setMinUseAmount(rs.getBigDecimal("minUseAmount"));
                bean.setCan叠加(rs.getBoolean("can叠加"));
                beans.add(bean);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return beans;
    }

    public Coupon get(int id){
        Coupon bean = null;
        String sql = "select * from coupon where deleteAt is null and id=?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setInt(1,id);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                bean = new Coupon();
                bean.setId(rs.getInt("id"));
                bean.setName(rs.getString("name"));
                bean.setType(rs.getString("type"));
                bean.setThreshold(rs.getBigDecimal("threshold"));
                bean.setValue(rs.getBigDecimal("value"));
                bean.setStartTime(rs.getTimestamp("startTime"));
                bean.setEndTime(rs.getTimestamp("endTime"));
                bean.setMinUseAmount(rs.getBigDecimal("minUseAmount"));
                bean.setCan叠加(rs.getBoolean("can叠加"));
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return bean;
    }
}