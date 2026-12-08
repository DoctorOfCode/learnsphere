package com.learnsphere.controller;

import com.learnsphere.model.Result;
import com.learnsphere.model.User;
import com.learnsphere.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * REST-style JSON endpoint toggling a course in the authenticated user's wishlist.
 */
@WebServlet("/api/wishlist/toggle")
public class WishlistApiServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = requireUser(req);
        long courseId = requirePositiveLong(req.getParameter("courseId"), "courseId");
        boolean saved = services(req).getWishlistService().toggle(user.getId(), courseId);
        JsonUtil.writeJson(resp, HttpServletResponse.SC_OK,
                Result.ok(Map.of("saved", saved, "courseId", courseId),
                        saved ? "Added to wishlist." : "Removed from wishlist."));
    }
}
