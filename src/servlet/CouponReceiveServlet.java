package servlet;

import bean.Coupon;
import bean.User;
import service.CouponService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/coupon_receive")
public class CouponReceiveServlet extends HttpServlet {
    private CouponService couponService = new CouponService();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            response.sendRedirect("coupon_list.jsp?error=invalid_coupon");
            return;
        }
        
        try {
            int couponId = Integer.parseInt(idStr);
            Coupon coupon = couponService.getCoupon(couponId);
            
            if (coupon == null) {
                response.sendRedirect("coupon_list.jsp?error=coupon_not_found");
                return;
            }
            
            // 检查是否已经领取过该优惠券
            // 可以在此处添加逻辑，限制每个用户只能领取一次
            
            couponService.receiveCoupon(user, coupon);
            response.sendRedirect("coupon_list.jsp?success=received");
            
        } catch (NumberFormatException e) {
            response.sendRedirect("coupon_list.jsp?error=invalid_id");
        }
    }
}