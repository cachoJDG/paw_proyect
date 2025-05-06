package ar.edu.itba.paw.webapp.form.user;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;



import java.time.LocalDate;


public class UserDetailsForm extends UserForm{

        /// TODO implement language
        @Pattern(regexp = "es|en" )
        private String language;

        public String getLanguage(){ return language;}
        public void setLanguage(String language){ this.language = language;}


}
