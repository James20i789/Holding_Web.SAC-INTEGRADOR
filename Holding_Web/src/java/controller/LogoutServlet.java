package controller;

import Util.JsonUtil;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * GET /api/logout
 * Invalida la sesion y responde ok.
 */
@WebServlet("/api/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json;charset=UTF-8");

        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }

        resp.getWriter().write(JsonUtil.ok("Sesión cerrada"));
    }
}