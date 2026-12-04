package org.csu.mybookstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 结算表单：收货人三项信息。
 * 手机号只校验非空与长度，不加正则强校验——演示数据形如「138 0013 6621」，
 * 带空格的合法输入会被正则误杀。
 */
@Data
public class CheckoutForm {

    @NotBlank(message = "请填写收货人")
    @Size(max = 50, message = "收货人最长 50 个字符")
    private String receiverName;

    @NotBlank(message = "请填写手机号")
    @Size(max = 50, message = "手机号最长 50 个字符")
    private String receiverPhone;

    @NotBlank(message = "请填写收货地址")
    @Size(max = 255, message = "收货地址最长 255 个字符")
    private String receiverAddress;

}
