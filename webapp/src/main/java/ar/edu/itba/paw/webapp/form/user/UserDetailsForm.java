package ar.edu.itba.paw.webapp.form.user;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;



import java.time.LocalDate;


public class UserDetailsForm {


        @NotBlank
        @Size(min = 2, max = 50)
        private String firstName;

        @NotBlank
        @Size(min = 2, max = 50)
        private String lastName;

        @DateTimeFormat(pattern = "dd/MM/yyyy")
        private LocalDate birthDate;

        @NotBlank
        @Size(min = 2, max = 50)
        private String gender;

        /// TODO implement language
        @Pattern(regexp = "es|en" )
        private String language;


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
        public String getLanguage(){ return language;}
        public void setLanguage(String language){ this.language = language;}


}
