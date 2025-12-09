package servlet;

import bean.Order;
import bean.User;
import bean.UserCoupon;
import service.CouponService;
import service.MemberService;
import service.OrderService;
import util.CommonUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/order_checkout")
public class OrderCheckoutServlet extends HttpServlet {
    private OrderService orderService = new OrderService();
    private CouponService couponService = new CouponService();
    private MemberService memberService = new MemberService();
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        // 获取订单信息
        String address = request.getParameter("address");
        String receiver = request.getParameter("receiver");
        String mobile = request.getParameter("mobile");
        String userMessage = request.getParameter("userMessage");
        BigDecimal orderSum = new BigDecimal(request.getParameter("sum"));
        
        // 获取使用的优惠券ID
        String[] couponIds = request.getParameterValues("couponIds");
        List<UserCoupon> usedCoupons = new ArrayList<>();
        
        if (couponIds != null && couponIds.length > 0) {
            List<UserCoupon> userCoupons = couponService.listByUser(user.getId());
            for (String cid : couponIds) {
                int couponId = Integer.parseInt(cid);
                for (UserCoupon uc : userCoupons) {
                    if (uc.getCoupon().getId() == couponId) {
                        if (couponService.validateCoupon(uc, orderSum)) {
                            usedCoupons.add(uc);
                        }
                    }
                }
            }
        }
        
        // 计算优惠券折扣
        BigDecimal couponDiscount = couponService.calculateTotalDiscount(usedCoupons, orderSum);
        
        // 计算会员折扣
        BigDecimal memberDiscount = memberService.calculateMemberDiscount(user, orderSum.subtract(couponDiscount));
        
        // 获取使用积分数量
        int usedPoints = 0;
        String pointsParam = request.getParameter("usedPoints");
        if (pointsParam != null && !pointsParam.isEmpty()) {
            usedPoints = Integer.parseInt(pointsParam);
            if (usedPoints > user.getPoints()) {
                usedPoints = user.getPoints();
            }
        }
        
        // 计算积分抵扣
        BigDecimal pointsDiscount = memberService.usePoints(user, usedPoints);
        
        // 创建订单
        Order order = new Order();
        order.setUser(user);
        order.setOrderCode(CommonUtils.generateUUID().substring(0, 16));
        order.setAddress(address);
        order.setReceiver(receiver);
        order.setMobile(mobile);
        order.setUserMessage(userMessage);
        order.setSum(orderSum);
        order.setCouponDiscount(couponDiscount.add(memberDiscount));
        order.setPointsDiscount(pointsDiscount);
        order.setUsedPoints(usedPoints);
        
        // 保存订单
        orderService.add(order);
        
        // 标记优惠券为已使用
        couponService.markCouponsAsUsed(usedCoupons, order);
        
        // 计算并添加订单积分
        int obtainedPoints = memberService.calculateObtainedPoints(order);
        memberService.addPoints(user, obtainedPoints);
        order.setObtainedPoints(obtainedPoints);
        orderService.update(order);
        
        // 跳转到订单成功页面
        response.sendRedirect("order_success?id=" + order.getId());
    }
}