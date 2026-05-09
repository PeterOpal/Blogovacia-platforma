package sk.ukf.blogovaciaplatforma.validation;

public class PasswordValidation {

    public String isPasswordValid(String password, String confirmPassword) {
        if (password.equals(confirmPassword)) {
            return validate(password);
        } else{
            return "Heslá sa nezhodujú.";
        }
    }

    public String validate(String password) {
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasNumber = false;
        boolean hasSpecialChar = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (Character.isDigit(c)) {
                hasNumber = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecialChar = true;
            }
        }

        if (!hasUppercase) {
            return "Heslo musí obsahovať aspoň jedno veľké písmeno.";
        }

        if (!hasLowercase) {
            return "Heslo musí obsahovať aspoň jedno malé písmeno.";
        }

        if (!hasNumber) {
            return "Heslo musí obsahovať aspoň jedno číslo.";
        }

        if (!hasSpecialChar) {
            return "Heslo musí obsahovať aspoň jeden špeciálny znak (napr. @, #, $, %).";
        }

        return "OK";
    }
}
