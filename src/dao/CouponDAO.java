package dao;

import bean.Coupon;
import util.DBUtil;
import util.DateUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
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
        String sql = "insert into coupon (`name`,type,threshold,value,limit_,startTime,endTime,stock,applicableScope,scopeId,canCombine,description) values (?,?,?,?,?,?,?,?,?,?,?,?)";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,bean.getName());
            ps.setString(2, bean.getType());
            ps.setInt(3, bean.getThreshold());
            ps.setInt(4, bean.getValue());
            ps.setInt(5, bean.getLimit());
            ps.setTimestamp(6, new Timestamp(bean.getStartTime().getTime()));
            ps.setTimestamp(7, new Timestamp(bean.getEndTime().getTime()));
            ps.setInt(8, bean.getStock());
            ps.setString(9, bean.getApplicableScope());
            ps.setInt(10, bean.getScopeId());
            ps.setBoolean(11, bean.isCanCombine());
            ps.setString(12, bean.getDescription());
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
        String sql = "update coupon set name = ?, type = ?, threshold = ?, value = ?, limit_ = ?, startTime = ?, endTime = ?, stock = ?, applicableScope = ?, scopeId = ?, canCombine = ?, description = ? where deleteAt is null and id = ?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1,bean.getName());
            ps.setString(2, bean.getType());
            ps.setInt(3, bean.getThreshold());
            ps.setInt(4, bean.getValue());
            ps.setInt(5, bean.getLimit());
            ps.setTimestamp(6, new Timestamp(bean.getStartTime().getTime()));
            ps.setTimestamp(7, new Timestamp(bean.getEndTime().getTime()));
            ps.setInt(8, bean.getStock());
            ps.setString(9, bean.getApplicableScope());
            ps.setInt(10, bean.getScopeId());
            ps.setBoolean(11, bean.isCanCombine());
            ps.setString(12, bean.getDescription());
            ps.setInt(13, bean.getId());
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
        String sql = "select * from coupon where deleteAt is null and startTime <= ? and endTime >= ? and stock > 0 limit ?,?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setTimestamp(1, new Timestamp(new Date().getTime()));
            ps.setTimestamp(2, new Timestamp(new Date().getTime()));
            ps.setInt(3,start);
            ps.setInt(4,count);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                Coupon bean = new Coupon();
                bean.setId(rs.getInt("id"));
                bean.setName(rs.getString("name"));
                bean.setType(rs.getString("type"));
                bean.setThreshold(rs.getInt("threshold"));
                bean.setValue(rs.getInt("value"));
                bean.setLimit(rs.getInt("limit_"));
                bean.setStartTime(rs.getTimestamp("startTime"));
                bean.setEndTime(rs.getTimestamp("endTime"));
                bean.setStock(rs.getInt("stock"));
                bean.setApplicableScope(rs.getString("applicableScope"));
                bean.setScopeId(rs.getInt("scopeId"));
                bean.setCanCombine(rs.getBoolean("canCombine"));
                bean.setDescription(rs.getString("description"));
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
                bean.setThreshold(rs.getInt("threshold"));
                bean.setValue(rs.getInt("value"));
                bean.setLimit(rs.getInt("limit_"));
                bean.setStartTime(rs.getTimestamp("startTime"));
                bean.setEndTime(rs.getTimestamp("endTime"));
                bean.setStock(rs.getInt("stock"));
                bean.setApplicableScope(rs.getString("applicableScope"));
                bean.setScopeId(rs.getInt("scopeId"));
                bean.setCanCombine(rs.getBoolean("canCombine"));
                bean.setDescription(rs.getString("description"));
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return bean;
    }

    /**
     * 获取可用优惠券列表（未过期、有库存）
     */
    public List<Coupon> listAvailable(){
        return list(0, Short.MAX_VALUE);
    }
}