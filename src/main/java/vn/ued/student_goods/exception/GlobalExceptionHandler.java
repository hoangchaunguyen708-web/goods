package vn.ued.student_goods.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import vn.ued.student_goods.common.BusinessException;
import vn.ued.student_goods.common.Flash;
import vn.ued.student_goods.common.WebUtil;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public String business(BusinessException e, HttpServletRequest req, HttpSession session) {
        Flash.error(session, e.getMessage());
        return "redirect:" + WebUtil.back(req, "/");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tooLarge(HttpServletRequest req, HttpSession session) {
        Flash.error(session, "Ảnh vượt quá dung lượng cho phép (tối đa 5MB mỗi ảnh, 30MB mỗi lần gửi).");
        return "redirect:" + WebUtil.back(req, "/");
    }
}
