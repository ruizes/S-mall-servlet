package servlet;

import bean.Coupon;
import bean.User;
import service.CouponService;
import service.MemberService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class OrderCheckoutServlet extends HttpServlet {
    private CouponService couponService = new CouponService();
    private MemberService memberService = new MemberService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=utf-8");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if(user == null){
            response.getWriter().write("请先登录");
            return;
        }
        // 获取订单信息
        String orderTotalStr = request.getParameter("orderTotal");
        int orderTotal = Integer.parseInt(orderTotalStr);
        int finalTotal = orderTotal;
        // 获取选中的优惠券
        String[] couponIds = request.getParameterValues("couponIds");
        List<Coupon> selectedCoupons = new ArrayList<>();
        List<Integer> userCouponIds = new ArrayList<>();
        int totalDiscount = 0;
        // 优惠券校验和计算
        if(couponIds != null && couponIds.length >0){
            List<Coupon> availableCoupons = couponService.listAvailableCoupons(user.getId());
            // 校验优惠券是否属于当前用户
            for(String couponIdStr : couponIds){
                int couponId = Integer.parseInt(couponIdStr);
                for(Coupon c : availableCoupons){
                    if(c.getId() == couponId){
                        selectedCoupons.add(c);
                        break;
                    }
                }
            }
            // 校验优惠券组合规则
            String validateResult = couponService.validateCouponCombination(selectedCoupons, orderTotal);
            if(!"ok".equals(validateResult)){
                response.getWriter().write(validateResult);
                return;
            }
            // 计算总优惠金额
            for(Coupon c : selectedCoupons){
                totalDiscount += couponService.calculateDiscount(c, orderTotal);
            }
            finalTotal -= totalDiscount;
        }
        // 积分抵扣
        String usePointsStr = request.getParameter("usePoints");
        int pointDeduction = 0;
        if(usePointsStr != null && !"0".equals(usePointsStr)){
            int usePoints = Integer.parseInt(usePointsStr);
            pointDeduction = memberService.calculatePointDeduction(user, usePoints, finalTotal);
            finalTotal -= pointDeduction;
            // 扣除用户积分
            int actualUsePoints = pointDeduction * 100; // 1元=100积分
            memberService.usePoints(user.getId(), actualUsePoints);
        }
        // 创建订单逻辑...
        int orderId = createOrder(request, user, orderTotal, totalDiscount, pointDeduction, finalTotal);
        // 使用优惠券
        if(!userCouponIds.isEmpty()){
            couponService.useCoupons(userCouponIds, orderId);
        }
        // 增加用户积分
        memberService.addPoints(user.getId(), finalTotal);
        // 返回结果
        response.getWriter().write("下单成功，订单金额：" + orderTotal + "元，优惠：" + totalDiscount + "元，积分抵扣：" + pointDeduction + "元，实付：" + finalTotal + "元");
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if(user == null){
            response.sendRedirect("login.jsp");
            return;
        }
        // 获取用户可用优惠券
        List<Coupon> availableCoupons = couponService.listAvailableCoupons(user.getId());
        request.setAttribute("availableCoupons", availableCoupons);
        // 获取会员信息
        String levelName = memberService.getLevelName(user.getLevel());
        String privilege = memberService.getLevelPrivilege(user.getLevel());
        double progress = memberService.getLevelProgress(user);
        request.setAttribute("levelName", levelName);
        request.setAttribute("privilege", privilege);
        request.setAttribute("levelProgress", progress);
        request.setAttribute("currentPoints", user.getPoints());
        request.getRequestDispatcher("checkout.jsp").forward(request, response);
    }

    /**
     * 创建订单（需要结合现有订单逻辑实现）
     */
    private int createOrder(HttpServletRequest request, User user, int orderTotal, int discount, int pointDeduction, int finalTotal){
        // 这里需要结合现有项目的订单创建逻辑实现
        // 暂时返回模拟订单ID
        return (int)(System.currentTimeMillis()/1000);
    }
}