package ar.edu.itba.paw.webapp.form.user;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Past;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;



import java.time.LocalDate;


public class UserDetailsForm {


        @Size(min = 1, max = 50)
        private String firstName;

        @Size(min = 1, max = 50)
        private String lastName;

        @DateTimeFormat(pattern = "dd/MM/yyyy")
        private LocalDate birthDate;

        private String gender;

        /// TODO implement language
        //private Enum language;


        public String getFirstName() {
            return firstName;
        }
        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }
        public String getLastName() {
            return lastName;
        }
        public void setLastName(String lastName) {
            this.lastName = lastName;
        }
        public LocalDate getBirthDate() {
            return birthDate;
        }
        public void setBirthDate(LocalDate birthDate) {
            this.birthDate = birthDate;
        }
        public String getGender(){
            return gender;
        }
        public void setGender(String gender){
            this.gender = gender;
        }

}
