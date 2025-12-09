package dao;

import bean.UserCoupon;
import util.DBUtil;
import util.DateUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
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
        String sql = "insert into user_coupon (userId,couponId,status,receiveTime) values (?,?,?,?)";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setInt(1,bean.getUserId());
            ps.setInt(2, bean.getCouponId());
            ps.setString(3, bean.getStatus());
            ps.setTimestamp(4, new Timestamp(bean.getReceiveTime().getTime()));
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
        String sql = "update user_coupon set status = ?, useTime = ?, orderId = ? where deleteAt is null and id = ?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setString(1,bean.getStatus());
            if(bean.getUseTime() != null)
                ps.setTimestamp(2, new Timestamp(bean.getUseTime().getTime()));
            else
                ps.setNull(2, Types.TIMESTAMP);
            ps.setInt(3, bean.getOrderId());
            ps.setInt(4, bean.getId());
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
                bean.setUserId(rs.getInt("userId"));
                bean.setCouponId(rs.getInt("couponId"));
                bean.setStatus(rs.getString("status"));
                bean.setReceiveTime(rs.getTimestamp("receiveTime"));
                bean.setUseTime(rs.getTimestamp("useTime"));
                bean.setOrderId(rs.getInt("orderId"));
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
                bean.setUserId(rs.getInt("userId"));
                bean.setCouponId(rs.getInt("couponId"));
                bean.setStatus(rs.getString("status"));
                bean.setReceiveTime(rs.getTimestamp("receiveTime"));
                bean.setUseTime(rs.getTimestamp("useTime"));
                bean.setOrderId(rs.getInt("orderId"));
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return bean;
    }

    /**
     * 根据用户ID获取未使用的优惠券
     */
    public List<UserCoupon> listUnusedByUserId(int userId){
        List<UserCoupon> beans = new ArrayList<>();
        String sql = "select uc.* from user_coupon uc join coupon c on uc.couponId = c.id where uc.deleteAt is null and uc.status = 'unused' and c.endTime >= ? and uc.userId = ?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setTimestamp(1, new Timestamp(new Date().getTime()));
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                UserCoupon bean = new UserCoupon();
                bean.setId(rs.getInt("id"));
                bean.setUserId(rs.getInt("userId"));
                bean.setCouponId(rs.getInt("couponId"));
                bean.setStatus(rs.getString("status"));
                bean.setReceiveTime(rs.getTimestamp("receiveTime"));
                bean.setUseTime(rs.getTimestamp("useTime"));
                bean.setOrderId(rs.getInt("orderId"));
                beans.add(bean);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return beans;
    }

    /**
     * 查询用户已领取某个优惠券的次数
     */
    public int countReceived(int userId, int couponId){
        int count = 0;
        String sql = "select count(*) from user_coupon where deleteAt is null and userId = ? and couponId = ?";
        try(Connection c = DBUtil.getConnection();
            PreparedStatement ps = c.prepareStatement(sql)){
            ps.setInt(1, userId);
            ps.setInt(2, couponId);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                count = rs.getInt(1);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return count;
    }
}