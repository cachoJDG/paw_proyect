package ar.edu.itba.paw.webapp.form.user;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Past;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;



import java.time.LocalDate;


public class UserDetailsForm {
        @NotBlank
        @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$")
        private String password;
        //@Size(min = 6, max = 100)
        private String repeatPassword;

        @NotBlank
        @Size(min = 1, max = 50)
        private String firstName;
        @NotBlank
        @Size(min = 1, max = 50)
        private String lastName;

        @DateTimeFormat(pattern = "dd/MM/yyyy")
        private LocalDate birthDate;
        @NotBlank
        private String gender;

        /// TODO implement language
        //private Enum language;

        public String getPassword() {
            return password;
        }
        public void setPassword(String password) {
            this.password = password;
        }
        public String getRepeatPassword() {
            return repeatPassword;
        }
        public void setRepeatPassword(String repeatPassword) {
            this.repeatPassword = repeatPassword;
        }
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
