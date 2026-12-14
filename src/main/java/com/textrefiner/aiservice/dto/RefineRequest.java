package com.textrefiner.aiservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RefineRequest {

    // chat-service의 MessageRequest, ChatRoomCreateRequest와 같은 제한을 유지할 것
    @NotBlank(message = "다듬을 문장을 입력해주세요.")
    @Size(max = 1000, message = "다듬을 문장은 1000자 이하여야 합니다.")
    @Pattern(regexp = "(?s)\\s*\\S.*\\S\\s*", message = "다듬을 문장이 너무 짧습니다. 2글자 이상 입력해주세요.")
    private String text; // 다듬고 싶은 원본 텍스트

    // 줄바꿈과 따옴표, 괄호류 기호 일부를 막아 지시문을 끼워 넣기 어렵게 한다
    @NotBlank(message = "대상(relation)을 입력해주세요.")
    @Size(max = 30, message = "대상(relation)은 30자 이하여야 합니다.")
    @Pattern(regexp = "^[\\p{L}\\p{M}\\p{N} .,()·/&'_~-]+$", message = "대상(relation)에 사용할 수 없는 문자가 있습니다.")
    private String relation; // 관계
}
