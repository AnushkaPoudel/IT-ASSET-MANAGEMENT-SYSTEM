package org.app.itassetmanagementsystem.model;


import jakarta.persistence.*;
import lombok.*;
import org.app.itassetmanagementsystem.enums.AssetStatus;

import java.time.LocalDate;

@Entity
@Table(name ="assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String assetCode;
    @Column(nullable = false)
    private String assetName;
    @Column(nullable = false)
    private String category;
    private String brand;
    private String model;
    @Column(unique = true)
    private String serialNumber;
    private LocalDate purchaseDate;
    private LocalDate warrantyExpiry;
    @Enumerated(EnumType.STRING)
    private AssetStatus status;
    private String location;
    private String assetCondition;




}
