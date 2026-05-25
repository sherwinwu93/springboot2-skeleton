package com.wusd.skeleton.entity;

import com.wusd.skeleton.entity.po.BasisVwDisplay;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;


@Data
@ApiModel(description = "sfa合同状态更新参数")
public class SfaContractStatusUpdateRequest {
    @ApiModelProperty(value = "签约code", required = true)
    private String contractCode;

    @ApiModelProperty(value = "签约状态", example = "3", dataType = "int", required = true, allowableValues = "2, 3, 4")
    private Integer sfaStatus;

    @ApiModelProperty(value ="签约类型", example = "1", dataType = "int", allowableValues = "1,2,3")
    private Integer sfaContractType;

    @ApiModelProperty(value ="签约编码(协议编号)-电子签约")
    private String sfaContractCode;

    @ApiModelProperty(value = "更新人", required = true)
    private String  updater;

    public SfaContractStatusUpdateRequest() {}
    public SfaContractStatusUpdateRequest(BasisVwDisplay display) {
        this.contractCode = display.getMainCode();
        if (StringUtils.isNotBlank(display.getSignStatus())) this.sfaStatus = Integer.valueOf(display.getSignStatus());
        if (StringUtils.isNotBlank(display.getSignType())) this.sfaContractType = Integer.valueOf(display.getSignType());
        this.sfaContractCode = display.getSignNo();
        this.updater = display.getUpdateBy();
    }
}
