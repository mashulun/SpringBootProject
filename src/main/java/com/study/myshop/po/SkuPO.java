package com.study.myshop.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/** SKU 表 sku 对应实体。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkuPO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer skuId;

    private Long skuSpuId;

    private String skuName;

    private String skuSpuattr;

    private BigDecimal skuPrice;

    private BigDecimal skuOriginalprice;

    private BigDecimal skuCostprice;

    private Integer skuQuantity;

    private Integer sortno;

    private Date createtime;

    private Date updatetime;

    private Integer skuWarningQuantity;

    private Integer skuMaxQuantity;
}
