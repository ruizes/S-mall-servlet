package dao;

import bean.UserCoupon;
import bean.User;
import bean.Coupon;
import util.DBUtil;
import util.DateUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserCouponDAO {
    public int getTotal() {
        int total = 0;
        try (Connection c = DBUtil.getConnection();
             Statement s = c.createStatement()) {
            String sql = "select count(*) from user_coupon where deleteAt is null";
            ResultSet rs = s.executeQuery(sql);
            if(rs.next()){
                total = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }
    
    public void add(UserCoupon bean){
        String sql = "insert into user_coupon (`uid`,`coupon_id`,`receiveDate`,`useDate`,`status`,`orderId`) values (?,?,?,?,?,?)";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setInt(1,bean.getUser().getId());
            ps.setInt(2, bean.getCoupon().getId());
            ps.setTimestamp(3, DateUtil.d2t(bean.getReceiveDate()));
            ps.setTimestamp(4, DateUtil.d2t(bean.getUseDate()));
            ps.setString(5, bean.getStatus());
            ps.setInt(6, bean.getOrderId());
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
    
    public void update(UserCoupon bean){
        String sql = "update user_coupon set uid=?, coupon_id=?, receiveDate=?, useDate=?, status=?, orderId=? where deleteAt is null and id = ?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setInt(1,bean.getUser().getId());
            ps.setInt(2, bean.getCoupon().getId());
            ps.setTimestamp(3, DateUtil.d2t(bean.getReceiveDate()));
            ps.setTimestamp(4, DateUtil.d2t(bean.getUseDate()));
            ps.setString(5, bean.getStatus());
            ps.setInt(6, bean.getOrderId());
            ps.setInt(7,bean.getId());
            ps.execute();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public void delete(int id){
        String sql = "update user_coupon set deleteAt = ? where deleteAt is null and id = ?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setTimestamp(1, DateUtil.nowTimestamp());
            ps.setInt(2,id);
            ps.execute();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public List<UserCoupon> list(int start , int count){
        List<UserCoupon> beans = new ArrayList<>();
        String sql = "select * from user_coupon where deleteAt is null limit ?,?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setInt(1,start);
            ps.setInt(2,count);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                UserCoupon bean = new UserCoupon();
                bean.setId(rs.getInt("id"));
                bean.setReceiveDate(rs.getTimestamp("receiveDate"));
                bean.setUseDate(rs.getTimestamp("useDate"));
                bean.setStatus(rs.getString("status"));
                bean.setOrderId(rs.getInt("orderId"));
                
                UserDAO userDAO = new UserDAO();
                User user = userDAO.get(rs.getInt("uid"));
                bean.setUser(user);
                
                CouponDAO couponDAO = new CouponDAO();
                Coupon coupon = couponDAO.get(rs.getInt("coupon_id"));
                bean.setCoupon(coupon);
                
                beans.add(bean);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return beans;
    }
    
    public List<UserCoupon> listByUser(int uid){
        List<UserCoupon> beans = new ArrayList<>();
        String sql = "select * from user_coupon where deleteAt is null and uid=? and status='normal'";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setInt(1,uid);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                UserCoupon bean = new UserCoupon();
                bean.setId(rs.getInt("id"));
                bean.setReceiveDate(rs.getTimestamp("receiveDate"));
                bean.setUseDate(rs.getTimestamp("useDate"));
                bean.setStatus(rs.getString("status"));
                bean.setOrderId(rs.getInt("orderId"));
                
                UserDAO userDAO = new UserDAO();
                User user = userDAO.get(rs.getInt("uid"));
                bean.setUser(user);
                
                CouponDAO couponDAO = new CouponDAO();
                Coupon coupon = couponDAO.get(rs.getInt("coupon_id"));
                bean.setCoupon(coupon);
                
                beans.add(bean);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return beans;
    }

    public UserCoupon get(int id){
        UserCoupon bean = null;
        String sql = "select * from user_coupon where deleteAt is null and id=?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setInt(1,id);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                bean = new UserCoupon();
                bean.setId(rs.getInt("id"));
                bean.setReceiveDate(rs.getTimestamp("receiveDate"));
                bean.setUseDate(rs.getTimestamp("useDate"));
                bean.setStatus(rs.getString("status"));
                bean.setOrderId(rs.getInt("orderId"));
                
                UserDAO userDAO = new UserDAO();
                User user = userDAO.get(rs.getInt("uid"));
                bean.setUser(user);
                
                CouponDAO couponDAO = new CouponDAO();
                Coupon coupon = couponDAO.get(rs.getInt("coupon_id"));
                bean.setCoupon(coupon);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return bean;
    }
}