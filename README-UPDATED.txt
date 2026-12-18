# Magnus - Updated Project

## Run in Eclipse
0. If Eclipse shows "org.springframework.security cannot be resolved", read ECLIPSE-FIX-GUIDE.txt first.
1. Import this folder as an Existing Maven Project.
2. Make sure MySQL is running and the database `magnus_db` exists.
3. Set environment variable DB_PASSWORD to your MySQL root password
   (or edit spring.datasource.password in application.properties).
4. Run MagnusApplication.java as a Spring Boot App.
5. Open http://localhost:8082   (port is set once in application.properties)

## Login
- Log in with the user's EMAIL and password.
- Old accounts whose password was stored as plain text are upgraded to
  BCrypt automatically on their first login - use the same password.
- The old TemporaryPasswordReset class was REMOVED: it reset a password on
  every startup. If you ran the app with it, that account's password is
  currently:  Magnus@2027  - change it in Settings > Change Password.
- If the users table is empty, one Admin is created from the
  magnus.default-admin.* values in application.properties.

## Forgot password
Login page > Forgot Password > enter registered email + registered mobile
number > set a new password (valid 10 minutes, 5 wrong attempts = 15 min lock).
Admins can also reset any user at Settings > User Management > Reset a User's Password.

## Look & feel
static/css/magnus-common.css is linked on every page (same font family and
sizes). Each page keeps its own layout CSS.

## Language support
Settings page uses ?lang=en|te|hi|ur (session locale).
