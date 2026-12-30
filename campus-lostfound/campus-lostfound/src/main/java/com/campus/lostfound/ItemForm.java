package com.campus.lostfound;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

@Getter @Setter
public class ItemForm {
    @NotNull private Item.Type type = Item.Type.LOST;
    @NotBlank @Size(max = 100) private String name;
    @NotBlank private String category;
    @NotBlank private String color;
    @NotBlank private String building;
    @Size(max = 100) private String detail;
    @NotNull @PastOrPresent @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate eventDate;
    @Size(max = 2000) private String description;
}
