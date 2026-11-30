package com.projects.ecommerce.review.dto;

import com.projects.ecommerce.user.dto.UserDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDto {
    private Integer id;
    private Integer rating;
    private String comment;
    private Integer productId;
    private String productTitle;
    private Integer userId;
    private String userFirstname;
    private String userLastname;
    private String userImgUrl;
    private LocalDateTime createdAt;
}
