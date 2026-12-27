package com.retail.product.staff;

import com.retail.common.domain.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/store-staff")
public class StaffDirectoryController {
  public record ProfileInput(@NotBlank @Size(max = 150) String name,
      @NotBlank @Size(max = 150) String store, @NotBlank @Size(max = 100) String position,
      @NotBlank @Pattern(regexp = "Active|Inactive") String status) {}
  public record ProfileView(UUID id, String name, String store, String position, String status) {}

  private final StaffProfileRepository profiles;
  public StaffDirectoryController(StaffProfileRepository profiles) { this.profiles = profiles; }

  @GetMapping
  public List<ProfileView> list() {
    return profiles.findAllByOrderByNameAsc().stream().map(this::view).toList();
  }

  @PostMapping
  public ProfileView create(@Valid @RequestBody ProfileInput input) {
    return save(new StaffProfile(), input);
  }

  @PutMapping("/{id}")
  public ProfileView update(@PathVariable UUID id, @Valid @RequestBody ProfileInput input) {
    return save(find(id), input);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable UUID id) { profiles.delete(find(id)); }

  private StaffProfile find(UUID id) {
    return profiles.findById(id).orElseThrow(() -> new ResourceNotFoundException("Staff profile not found"));
  }

  private ProfileView save(StaffProfile profile, ProfileInput input) {
    profile.update(input.name().trim(), input.store().trim(), input.position().trim(), input.status());
    return view(profiles.save(profile));
  }

  private ProfileView view(StaffProfile p) {
    return new ProfileView(p.getId(), p.getName(), p.getStore(), p.getPosition(), p.getStatus());
  }
}
