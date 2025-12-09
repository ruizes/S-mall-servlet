package servlet;

import bean.User;
import service.CouponService;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class CouponReceiveServlet extends HttpServlet {
    private CouponService couponService = new CouponService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=utf-8");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if(user == null){
            response.getWriter().write("{\"code\":-1, \"msg\":\"请先登录\"}");
            return;
        }
        String couponIdStr = request.getParameter("couponId");
        if(couponIdStr == null || "".equals(couponIdStr)){
            response.getWriter().write("{\"code\":-1, \"msg\":\"参数错误\"}");
            return;
        }
        int couponId;
        try {
            couponId = Integer.parseInt(couponIdStr);
        } catch (NumberFormatException e) {
            response.getWriter().write("{\"code\":-1, \"msg\":\"参数错误\"}");
            return;
        }
        // 领取优惠券
        String result = couponService.receiveCoupon(user.getId(), couponId);
        if("领取成功".equals(result)){
            response.getWriter().write("{\"code\":0, \"msg\":\"" + result + "\"}");
        }else{
            response.getWriter().write("{\"code\":-1, \"msg\":\"" + result + "\"}");
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }
}