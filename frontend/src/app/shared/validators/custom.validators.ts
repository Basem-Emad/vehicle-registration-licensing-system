import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export class CustomValidators {

  static passwordStrength(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const value: string = control.value || '';
      if (!value) return null;
      const hasUpper   = /[A-Z]/.test(value);
      const hasLower   = /[a-z]/.test(value);
      const hasDigit   = /\d/.test(value);
      const hasMinLen  = value.length >= 6;
      if (hasUpper && hasLower && hasDigit && hasMinLen) return null;
      return {
        passwordStrength: {
          hasUpper,
          hasLower,
          hasDigit,
          hasMinLen
        }
      };
    };
  }

  static mustMatch(controlName: string, matchingControlName: string): ValidatorFn {
    return (group: AbstractControl): ValidationErrors | null => {
      const control  = group.get(controlName);
      const matching = group.get(matchingControlName);
      if (!control || !matching) return null;
      if (matching.errors && !matching.errors['mustMatch']) return null;
      if (control.value !== matching.value) {
        matching.setErrors({ mustMatch: true });
      } else {
        matching.setErrors(null);
      }
      return null;
    };
  }

  static positiveNumber(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const value = Number(control.value);
      if (isNaN(value) || value <= 0) return { positiveNumber: true };
      return null;
    };
  }

  static futureDate(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      if (!control.value) return null;
      const date = new Date(control.value);
      if (date <= new Date()) return { futureDate: true };
      return null;
    };
  }

  static vehicleYear(): ValidatorFn {
    return (control: AbstractControl): ValidationErrors | null => {
      const year = Number(control.value);
      const currentYear = new Date().getFullYear();
      if (isNaN(year) || year < 1900 || year > currentYear + 1) {
        return { vehicleYear: { min: 1900, max: currentYear + 1 } };
      }
      return null;
    };
  }
}
