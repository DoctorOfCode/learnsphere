package com.learnsphere.controller;

import com.learnsphere.model.Certificate;
import com.learnsphere.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Manages learner certificate gallery, public verification, and OpenPDF binary download.
 */
@WebServlet(urlPatterns = {"/certificates", "/certificates/download", "/certificates/verify"})
public class CertificateServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/certificates/download".equals(path)) {
            User user = requireUser(req);
            String code = req.getParameter("code");
            byte[] pdfBytes = services(req).getCertificateService().generatePdfBytes(user, code);

            resp.setContentType("application/pdf");
            resp.setHeader("Content-Disposition", "attachment; filename=\"LearnSphere-Certificate-" + code + ".pdf\"");
            resp.setContentLength(pdfBytes.length);
            resp.getOutputStream().write(pdfBytes);
            return;
        }

        if ("/certificates/verify".equals(path)) {
            String code = req.getParameter("code");
            Optional<Certificate> verified = services(req).getCertificateService().verifyByCode(code);
            req.setAttribute("verifyCode", code);
            req.setAttribute("verifiedCertificate", verified.orElse(null));
        }

        User user = requireUser(req);
        List<Certificate> certs = services(req).getCertificateService().getStudentCertificates(user.getId());
        req.setAttribute("certificates", certs);
        req.setAttribute("pageTitle", "My Certificates — LearnSphere");
        render(req, resp, "student/certificates.jsp");
    }
}
