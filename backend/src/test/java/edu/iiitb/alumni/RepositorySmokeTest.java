package edu.iiitb.alumni;

import edu.iiitb.alumni.entity.Alumni;
import edu.iiitb.alumni.entity.AlumniEducation;
import edu.iiitb.alumni.entity.AlumniOrganisation;
import edu.iiitb.alumni.repository.AlumniEducationRepository;
import edu.iiitb.alumni.repository.AlumniOrganisationRepository;
import edu.iiitb.alumni.repository.AlumniRepository;
import edu.iiitb.alumni.repository.OrganisationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Read-only smoke tests that run against the seeded MySQL database.
 * @Transactional rolls back after each test so reads leave no side-effects.
 * Run with: DB_PASSWORD=<your-password> ./mvnw test
 */
@SpringBootTest
@Transactional
class RepositorySmokeTest {

    @Autowired AlumniRepository alumniRepository;
    @Autowired AlumniEducationRepository alumniEducationRepository;
    @Autowired AlumniOrganisationRepository alumniOrganisationRepository;
    @Autowired OrganisationRepository organisationRepository;

    @Test
    void organisationsCount_is10() {
        assertThat(organisationRepository.count()).isEqualTo(10L);
    }

    @Test
    void search_withNoFilters_returnsAll5Alumni() {
        List<Alumni> results = alumniRepository.search(null, null);

        assertThat(results).hasSize(5);
        // JOIN FETCH means the student proxy is already initialised — accessing names
        // must not throw a LazyInitializationException.
        results.forEach(a -> assertThat(a.getStudent().getFirstName()).isNotBlank());
    }

    @Test
    void findAllForAlumni_loadsOrganisationName() {
        Alumni rahul = alumniRepository
                .findByEmailIgnoreCase("dhananjaywa2002@gmail.com")
                .orElseThrow(() -> new AssertionError("First alumnus not found — did you run reset_db.sh?"));

        List<AlumniOrganisation> stints =
                alumniOrganisationRepository.findAllForAlumni(rahul.getId());

        assertThat(stints).isNotEmpty();
        // JOIN FETCH on ao.organisation means the name is loaded without an extra SELECT.
        stints.forEach(ao -> assertThat(ao.getOrganisation().getName()).isNotBlank());
    }

    @Test
    void ownershipCheck_wrongAlumnus_returnsEmpty() {
        Alumni alumni1 = alumniRepository
                .findByEmailIgnoreCase("dhananjaywa2002@gmail.com").orElseThrow();
        Alumni alumni2 = alumniRepository
                .findByEmailIgnoreCase("ananya.rao@example.com").orElseThrow();

        // Grab an education record that belongs to alumni2.
        List<AlumniEducation> edu2 =
                alumniEducationRepository.findByAlumni_IdOrderByPassingYearDesc(alumni2.getId());
        assertThat(edu2).isNotEmpty();
        Long edu2RecordId = edu2.get(0).getId();

        // Using alumni2's record id but alumni1's id as the owner must return empty.
        assertThat(alumniEducationRepository.findByIdAndAlumni_Id(edu2RecordId, alumni1.getId()))
                .isEmpty();
    }
}
