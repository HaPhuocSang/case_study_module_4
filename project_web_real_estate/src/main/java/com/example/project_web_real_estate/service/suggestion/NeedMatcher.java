package com.example.project_web_real_estate.service.suggestion;

import com.example.project_web_real_estate.entity.Customer;
import com.example.project_web_real_estate.entity.CustomerNeed;
import com.example.project_web_real_estate.entity.RealEstate;

import java.text.Normalizer;
import java.util.Locale;

/** Tiêu chí ghép nhu cầu mua với bất động sản, dùng chung cho gợi ý và tạo giao dịch. */
public final class NeedMatcher {
    private NeedMatcher() {
    }

    public static boolean matches(CustomerNeed need, RealEstate realEstate) {
        Customer buyer = need.getCustomer();
        Customer seller = realEstate.getSeller();
        return !Boolean.TRUE.equals(buyer.getIsDeleted()) && buyer.hasType("BUYER")
                && !Boolean.TRUE.equals(seller.getIsDeleted()) && seller.hasType("SELLER")
                && !buyer.getId().equals(seller.getId())
                && need.getType().getId().equals(realEstate.getType().getId())
                && sameText(need.getCity(), realEstate.getCity())
                && (need.getDistrict() == null || need.getDistrict().isBlank() || sameText(need.getDistrict(), realEstate.getDistrict()))
                && (need.getDirection() == null || (realEstate.getDirection() != null
                        && need.getDirection().getId().equals(realEstate.getDirection().getId())))
                && realEstate.getArea().compareTo(need.getMinArea()) >= 0
                && realEstate.getArea().compareTo(need.getMaxArea()) <= 0
                && realEstate.getTotalPrice().compareTo(need.getBudget()) <= 0;
    }

    /** Bỏ qua hoa/thường, khoảng trắng thừa và cách gõ dấu tiếng Việt (dựng sẵn hay tổ hợp). */
    private static boolean sameText(String a, String b) {
        return a != null && b != null && normalize(a).equals(normalize(b));
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFC).trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
