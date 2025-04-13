package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Size;


import java.time.LocalDate;

public class UserDetailsForm {
        //@Size(min = 6, max = 100)
        private String password;
        //@Size(min = 6, max = 100)
        private String repeatPassword;

        private String firstName;
        private String lastName;
        private LocalDate birthDate;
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
