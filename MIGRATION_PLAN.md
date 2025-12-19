# JSF to Angular Migration Plan
## Student Tracking Application

**Date:** December 19, 2025  
**Current Technology:** JavaServer Faces (JSF) 2.3 + Spring Boot 2.5.1  
**Target Technology:** Angular 18+ + Spring Boot REST API

---

## Table of Contents
1. [Executive Summary](#executive-summary)
2. [Current Application Analysis](#current-application-analysis)
3. [Existing Functionality Documentation](#existing-functionality-documentation)
4. [REST API Design](#rest-api-design)
5. [Angular Application Architecture](#angular-application-architecture)
6. [Migration Strategy](#migration-strategy)
7. [Implementation Phases](#implementation-phases)
8. [Testing Strategy](#testing-strategy)
9. [Deployment Plan](#deployment-plan)
10. [Risk Assessment](#risk-assessment)

---

## 1. Executive Summary

### Migration Goals
- **Decouple** the presentation layer from backend services
- **Modernize** the UI with Angular for better user experience
- **Implement** RESTful APIs following microservices best practices
- **Preserve** all existing functionality
- **Improve** maintainability, scalability, and testability

### Key Benefits
- Modern, responsive UI with Angular
- API-first architecture enabling future mobile/third-party integrations
- Improved performance with client-side rendering
- Better separation of concerns
- Enhanced developer experience with TypeScript

---

## 2. Current Application Analysis

### Technology Stack
- **Backend:** Spring Boot 2.5.1, Spring Data JPA, Spring Security
- **Frontend:** JSF 2.3 (Mojarra), XHTML templates
- **Database:** H2 in-memory (development), supports MySQL (production)
- **Authentication:** Form-based with Spring Security
- **Build Tool:** Maven

### Application Modules

#### Entities (Domain Model)
1. **Student** - Student information and profiles
2. **Teacher** - Teacher/instructor information
3. **Course** - Course catalog and management
4. **User** - System user accounts
5. **Role** - User roles (ADMIN, TEACHER, STUDENT)
6. **Advertisement** - Announcements and notices
7. **Contact** - Contact form submissions

#### Current JSF Pages (24 pages)

**Public Pages:**
- `home.xhtml` - Landing page with advertisements
- `login.xhtml` - User authentication
- `about.xhtml` - About the system
- `contact.xhtml` - Contact form
- `view-advertisement.xhtml` - View advertisement details

**Student Management:**
- `students.xhtml` - List all students (with delete, update, view courses)
- `add-student.xhtml` - Create new student
- `update-student.xhtml` - Edit student information
- `student-profile.xhtml` - View student profile
- `student_courses.xhtml` - View/manage student's enrolled courses

**Teacher Management:**
- `teachers.xhtml` - List all teachers (with delete, update, view)
- `add-teacher.xhtml` - Create new teacher
- `update-teacher.xhtml` - Edit teacher information
- `teacher-profile.xhtml` - View teacher profile
- `view-teacher.xhtml` - View teacher details and assigned courses

**Course Management:**
- `courses.xhtml` - List all courses (with delete, update)
- `add-course.xhtml` - Create new course
- `update-course.xhtml` - Edit course information (assign teacher)

**Admin Functions:**
- `index.xhtml` - Dashboard/home after login
- `manage-users.xhtml` - User account management
- `manage-advertisements.xhtml` - Create/manage advertisements
- `contact-list.xhtml` - View contact form submissions
- `accessDenied.xhtml` - Access denied page

**Utility Pages:**
- `hello.xhtml` - Test/demo page

---

## 3. Existing Functionality Documentation

### 3.1 Authentication & Authorization

**Current Implementation:**
- Form-based authentication using Spring Security
- BCrypt password encryption
- Role-based access control (RBAC)
- Three roles: ADMIN, TEACHER, STUDENT

**User Roles & Permissions:**
- **ADMIN:** Full access to all features
  - Manage students, teachers, courses
  - Manage users and roles
  - Manage advertisements
  - View contact submissions
  
- **TEACHER:** Limited access
  - View own profile
  - View assigned courses
  - View students
  
- **STUDENT:** Restricted access
  - View own profile
  - View enrolled courses
  - View available courses

**Public Access:**
- Home page
- Login page
- About page
- Contact form
- View advertisements

### 3.2 Student Management Features

**List Students** (`StudentBean.getStudents()`)
- Display all students in a table
- Columns: ID, First Name, Last Name, Email
- Actions: Update, Delete, View Courses

**Create Student** (`StudentBean.saveStudent()`)
- Form fields: First Name, Last Name, Email
- Validation: Required fields
- Redirect to students list after save

**Update Student** (`StudentBean.updateStudent()`)
- Pre-populate form with existing data
- Same fields as create
- Redirect to students list after update

**Delete Student** (`StudentBean.deleteStudent(studentId)`)
- Confirmation dialog before delete
- Cascade delete student-course relationships

**View Student Profile** (`StudentProfileBean`)
- Display student details
- Show enrolled courses
- Navigation to courses

**Manage Student Courses** (`StudentBean.viewCourses()`)
- View currently enrolled courses
- Enroll in new courses
- Drop courses
- Display: Course ID, Name, Description, Teacher

### 3.3 Teacher Management Features

**List Teachers** (`TeacherBean.getTeachers()`)
- Display all teachers in a table
- Columns: ID, Name, Email, Phone Number
- Actions: Update, Delete, View Details

**Create Teacher** (`TeacherBean.saveTeacher()`)
- Form fields: Name, Email, Phone Number
- Validation: Required fields, email format, unique email
- Redirect to teachers list after save

**Update Teacher** (`TeacherBean.updateTeacher()`)
- Pre-populate form with existing data
- Same validation as create
- Redirect to teachers list after update

**Delete Teacher** (`TeacherBean.deleteTeacher(teacherId)`)
- Confirmation dialog before delete
- Set courses.teacher_id to NULL (cascade)

**View Teacher Profile** (`TeacherProfileBean`)
- Display teacher details
- List assigned courses
- Show number of courses taught

### 3.4 Course Management Features

**List Courses** (`CourseBean.getCourses()`)
- Display all courses in a table
- Columns: Course ID, Name, Description, Assigned Teacher
- Actions: Update, Delete

**Create Course** (`CourseBean.saveCourse()`)
- Form fields: Course Name, Description
- Teacher dropdown (optional)
- Assign teacher to course
- Redirect to courses list after save

**Update Course** (`CourseBean.prepareUpdate()`)
- Pre-populate form with course data
- Select currently assigned teacher in dropdown
- Allow reassignment of teacher
- Redirect to courses list after update

**Delete Course** (`CourseBean.deleteCourse(courseId)`)
- Confirmation dialog before delete
- Remove student-course relationships

**View Available Courses** (`CourseBean.getAvailableCourses()`)
- List courses for student enrollment
- Filter enrolled vs available

### 3.5 User Management Features (Admin Only)

**Manage Users** (`UserBean`)
- List all system users
- Display: Username, Role
- Create new user accounts
- Auto-generate temporary password (UUID)
- Assign role during creation
- Delete user accounts

**User Creation Flow:**
1. Admin enters username
2. Admin selects role (ADMIN/TEACHER/STUDENT)
3. System generates random password
4. Display generated password to admin
5. User receives credentials separately

### 3.6 Advertisement Management Features

**List Advertisements** (`AdvertisementBean.getAdvertisements()`)
- Display all advertisements
- Show: Title, Description, Date Posted
- Actions: View More, Update, Delete

**Create Advertisement** (`AdvertisementBean.saveAdvertisement()`)
- Form fields: Title, Description
- Date Posted auto-populated (current date)
- Accessible to ADMIN only

**Update Advertisement** (`AdvertisementBean.updateAdvertisement()`)
- Pre-populate form
- Same fields as create

**Delete Advertisement** (`AdvertisementBean.deleteAdvertisement(id)`)
- Confirmation dialog
- ADMIN only

**View Advertisement Details** (`AdvertisementBean.viewAdvertisement()`)
- Display full advertisement
- Show title, description, date
- Accessible to all users (including public)

**Home Page Advertisements:**
- Display recent advertisements on home page
- Card-based layout
- "View More" button for details

### 3.7 Contact Form Features

**Submit Contact** (`ContactBean.submitContact()`)
- Form fields: Name, Email, Message
- Available to public (unauthenticated users)
- Success message after submission
- Store in database

**View Contact Submissions** (`ContactBean.loadContactList()`)
- List all contact form submissions
- Display: Name, Email, Message
- ADMIN only access
- No reply functionality (view only)

### 3.8 Navigation & UI Components

**Header** (`fragments/header.xhtml`)
- Navigation menu
- Login/Logout buttons
- Role-based menu items
- Responsive Bootstrap navbar

**Footer** (`fragments/footer.xhtml`)
- Copyright information
- Links

**Dashboard** (`index.xhtml`)
- Landing page after authentication
- Role-based content
- Quick links to main features

---

## 4. REST API Design

### 4.1 API Architecture Principles

Following **REST** and **Microservices** best practices:

1. **Resource-Based URIs** - Use nouns, not verbs
2. **HTTP Methods** - Proper use of GET, POST, PUT, DELETE
3. **Stateless** - No session state on server
4. **JSON** - Standard data format
5. **HTTP Status Codes** - Meaningful responses
6. **Versioning** - API version in URL (`/api/v1/`)
7. **HATEOAS** - Hypermedia links (optional for Level 3 maturity)
8. **Pagination** - For list endpoints
9. **Filtering & Sorting** - Query parameters
10. **Security** - JWT tokens for authentication

### 4.2 API Endpoints Specification

#### Authentication API (`/api/v1/auth`)

```
POST   /api/v1/auth/login
POST   /api/v1/auth/logout
POST   /api/v1/auth/refresh
GET    /api/v1/auth/me
```

**POST /api/v1/auth/login**
```json
Request:
{
  "username": "admin",
  "password": "admin123"
}

Response: 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "admin",
  "roles": ["ROLE_ADMIN"],
  "expiresIn": 3600
}

Error: 401 Unauthorized
{
  "timestamp": "2025-12-19T15:30:00.000+00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid username or password",
  "path": "/api/v1/auth/login"
}
```

#### Students API (`/api/v1/students`)

```
GET    /api/v1/students                    - List all students (paginated)
GET    /api/v1/students/{id}               - Get student by ID
POST   /api/v1/students                    - Create new student
PUT    /api/v1/students/{id}               - Update student
DELETE /api/v1/students/{id}               - Delete student
GET    /api/v1/students/{id}/courses       - Get student's enrolled courses
POST   /api/v1/students/{id}/courses/{courseId}  - Enroll student in course
DELETE /api/v1/students/{id}/courses/{courseId}  - Drop course
```

**GET /api/v1/students?page=0&size=10&sort=lastName,asc**
```json
Response: 200 OK
{
  "content": [
    {
      "id": 2,
      "firstName": "John",
      "lastName": "Doe",
      "email": "john@luv2code.com",
      "enrolledCourses": 2
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": {"sorted": true, "orders": [{"property": "lastName", "direction": "ASC"}]}
  },
  "totalElements": 7,
  "totalPages": 1,
  "last": true,
  "first": true
}
```

**POST /api/v1/students**
```json
Request:
{
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane.smith@example.com"
}

Response: 201 Created
Location: /api/v1/students/9
{
  "id": 9,
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane.smith@example.com",
  "enrolledCourses": 0
}

Error: 400 Bad Request
{
  "timestamp": "2025-12-19T15:30:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "email",
      "message": "Email must be valid"
    }
  ]
}
```

#### Teachers API (`/api/v1/teachers`)

```
GET    /api/v1/teachers                    - List all teachers (paginated)
GET    /api/v1/teachers/{id}               - Get teacher by ID
POST   /api/v1/teachers                    - Create new teacher
PUT    /api/v1/teachers/{id}               - Update teacher
DELETE /api/v1/teachers/{id}               - Delete teacher
GET    /api/v1/teachers/{id}/courses       - Get teacher's assigned courses
```

**GET /api/v1/teachers/{id}**
```json
Response: 200 OK
{
  "teacherId": 1,
  "teacherName": "Alice Johnson",
  "email": "alice.johnson@example.com",
  "phoneNumber": "123-456-7890",
  "assignedCourses": [
    {
      "courseId": 7,
      "courseName": "English Literature",
      "description": "Study of major works of English literature from various periods."
    }
  ]
}

Error: 404 Not Found
{
  "timestamp": "2025-12-19T15:30:00.000+00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Teacher not found with id: 999"
}
```

#### Courses API (`/api/v1/courses`)

```
GET    /api/v1/courses                     - List all courses (paginated)
GET    /api/v1/courses/{id}                - Get course by ID
POST   /api/v1/courses                     - Create new course
PUT    /api/v1/courses/{id}                - Update course
DELETE /api/v1/courses/{id}                - Delete course
GET    /api/v1/courses/{id}/students       - Get enrolled students
GET    /api/v1/courses/available           - Get courses available for enrollment
```

**POST /api/v1/courses**
```json
Request:
{
  "courseName": "Advanced Java Programming",
  "description": "Deep dive into Java programming concepts and frameworks",
  "teacherId": 3
}

Response: 201 Created
Location: /api/v1/courses/15
{
  "courseId": 15,
  "courseName": "Advanced Java Programming",
  "description": "Deep dive into Java programming concepts and frameworks",
  "teacher": {
    "teacherId": 3,
    "teacherName": "Catherine Brown",
    "email": "catherine.brown@example.com"
  }
}
```

#### Users API (`/api/v1/users`) - Admin Only

```
GET    /api/v1/users                       - List all users (paginated)
GET    /api/v1/users/{id}                  - Get user by ID
POST   /api/v1/users                       - Create new user
PUT    /api/v1/users/{id}                  - Update user
DELETE /api/v1/users/{id}                  - Delete user
PUT    /api/v1/users/{id}/password         - Change password
```

**POST /api/v1/users**
```json
Request:
{
  "username": "newteacher",
  "roleId": 2
}

Response: 201 Created
{
  "id": 18,
  "username": "newteacher",
  "role": {
    "id": 2,
    "roleName": "TEACHER"
  },
  "temporaryPassword": "8f4d9e3a-5b2c-4d1e-9a7b-3c5d6e7f8a9b",
  "message": "User created successfully. Please share the temporary password securely."
}
```

#### Roles API (`/api/v1/roles`)

```
GET    /api/v1/roles                       - List all roles
GET    /api/v1/roles/{id}                  - Get role by ID
```

#### Advertisements API (`/api/v1/advertisements`)

```
GET    /api/v1/advertisements              - List all advertisements (paginated, public)
GET    /api/v1/advertisements/{id}         - Get advertisement by ID (public)
POST   /api/v1/advertisements              - Create advertisement (admin)
PUT    /api/v1/advertisements/{id}         - Update advertisement (admin)
DELETE /api/v1/advertisements/{id}         - Delete advertisement (admin)
GET    /api/v1/advertisements/recent?limit=6  - Get recent advertisements (public)
```

#### Contact API (`/api/v1/contact`)

```
GET    /api/v1/contact                     - List all contact submissions (admin)
GET    /api/v1/contact/{id}                - Get contact by ID (admin)
POST   /api/v1/contact                     - Submit contact form (public)
DELETE /api/v1/contact/{id}                - Delete contact submission (admin)
```

**POST /api/v1/contact**
```json
Request:
{
  "name": "John Visitor",
  "email": "john.visitor@example.com",
  "message": "I have a question about enrollment..."
}

Response: 201 Created
{
  "id": 5,
  "name": "John Visitor",
  "email": "john.visitor@example.com",
  "message": "I have a question about enrollment...",
  "submittedAt": "2025-12-19T15:30:00.000+00:00"
}
```

### 4.3 Error Response Standard

All error responses follow this structure:

```json
{
  "timestamp": "2025-12-19T15:30:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Detailed error message",
  "errors": [
    {
      "field": "fieldName",
      "message": "Field-specific error message"
    }
  ],
  "path": "/api/v1/resource"
}
```

### 4.4 Common HTTP Status Codes

- **200 OK** - Successful GET request
- **201 Created** - Successful POST (resource created)
- **204 No Content** - Successful DELETE
- **400 Bad Request** - Validation error
- **401 Unauthorized** - Authentication required
- **403 Forbidden** - Insufficient permissions
- **404 Not Found** - Resource not found
- **409 Conflict** - Duplicate resource
- **500 Internal Server Error** - Server error

---

## 5. Angular Application Architecture

### 5.1 Project Structure

```
student-tracking-angular/
├── src/
│   ├── app/
│   │   ├── core/                        # Singleton services, guards
│   │   │   ├── auth/
│   │   │   │   ├── auth.service.ts
│   │   │   │   ├── auth.guard.ts
│   │   │   │   ├── role.guard.ts
│   │   │   │   └── jwt.interceptor.ts
│   │   │   ├── services/
│   │   │   │   ├── api.service.ts
│   │   │   │   └── error-handler.service.ts
│   │   │   └── models/                  # Domain models/interfaces
│   │   │       ├── student.model.ts
│   │   │       ├── teacher.model.ts
│   │   │       ├── course.model.ts
│   │   │       ├── user.model.ts
│   │   │       └── ...
│   │   ├── shared/                      # Shared components, directives, pipes
│   │   │   ├── components/
│   │   │   │   ├── header/
│   │   │   │   ├── footer/
│   │   │   │   ├── loading-spinner/
│   │   │   │   └── confirmation-dialog/
│   │   │   ├── directives/
│   │   │   └── pipes/
│   │   ├── features/                    # Feature modules
│   │   │   ├── auth/
│   │   │   │   ├── login/
│   │   │   │   └── auth-routing.module.ts
│   │   │   ├── students/
│   │   │   │   ├── student-list/
│   │   │   │   ├── student-form/
│   │   │   │   ├── student-profile/
│   │   │   │   ├── student-courses/
│   │   │   │   ├── students.service.ts
│   │   │   │   └── students-routing.module.ts
│   │   │   ├── teachers/
│   │   │   │   ├── teacher-list/
│   │   │   │   ├── teacher-form/
│   │   │   │   ├── teacher-profile/
│   │   │   │   ├── teachers.service.ts
│   │   │   │   └── teachers-routing.module.ts
│   │   │   ├── courses/
│   │   │   │   ├── course-list/
│   │   │   │   ├── course-form/
│   │   │   │   ├── courses.service.ts
│   │   │   │   └── courses-routing.module.ts
│   │   │   ├── admin/
│   │   │   │   ├── user-management/
│   │   │   │   ├── advertisement-management/
│   │   │   │   ├── contact-list/
│   │   │   │   └── admin-routing.module.ts
│   │   │   ├── public/
│   │   │   │   ├── home/
│   │   │   │   ├── about/
│   │   │   │   ├── contact/
│   │   │   │   ├── view-advertisement/
│   │   │   │   └── public-routing.module.ts
│   │   │   └── dashboard/
│   │   │       └── dashboard.component.ts
│   │   ├── app.component.ts
│   │   ├── app.component.html
│   │   ├── app.routes.ts
│   │   └── app.config.ts
│   ├── assets/
│   │   ├── images/
│   │   └── i18n/                        # For internationalization
│   ├── environments/
│   │   ├── environment.ts
│   │   └── environment.prod.ts
│   └── styles.scss
├── angular.json
├── package.json
└── tsconfig.json
```

### 5.2 Key Angular Modules & Libraries

**Core Dependencies:**
- `@angular/core` (^18.0.0)
- `@angular/common`
- `@angular/router`
- `@angular/forms` (Reactive Forms)
- `@angular/common/http`

**UI Framework:**
- `@ng-bootstrap/ng-bootstrap` (Bootstrap 5)
- `bootstrap` (^5.3.0)

**State Management:**
- `@ngrx/store` (Optional - for complex state)
- Or use service-based state management with RxJS

**Authentication:**
- `@auth0/angular-jwt` (JWT token handling)

**Utilities:**
- `rxjs` (Reactive programming)
- `date-fns` (Date manipulation)

### 5.3 Component Architecture

#### Smart vs Presentational Components

**Smart Components (Container):**
- Manage state and business logic
- Inject services
- Handle routing
- Examples: `StudentListComponent`, `CourseFormComponent`

**Presentational Components (Dumb):**
- Receive data via `@Input()`
- Emit events via `@Output()`
- No direct service injection
- Pure UI logic
- Examples: `StudentCardComponent`, `ConfirmationDialogComponent`

### 5.4 Routing Configuration

```typescript
// app.routes.ts
export const routes: Routes = [
  {
    path: '',
    component: HomeComponent
  },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login.component')
      .then(m => m.LoginComponent)
  },
  {
    path: 'about',
    loadComponent: () => import('./features/public/about/about.component')
      .then(m => m.AboutComponent)
  },
  {
    path: 'contact',
    loadComponent: () => import('./features/public/contact/contact.component')
      .then(m => m.ContactComponent)
  },
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [AuthGuard]
  },
  {
    path: 'students',
    loadChildren: () => import('./features/students/students.routes')
      .then(m => m.STUDENTS_ROUTES),
    canActivate: [AuthGuard]
  },
  {
    path: 'teachers',
    loadChildren: () => import('./features/teachers/teachers.routes')
      .then(m => m.TEACHERS_ROUTES),
    canActivate: [AuthGuard]
  },
  {
    path: 'courses',
    loadChildren: () => import('./features/courses/courses.routes')
      .then(m => m.COURSES_ROUTES),
    canActivate: [AuthGuard]
  },
  {
    path: 'admin',
    loadChildren: () => import('./features/admin/admin.routes')
      .then(m => m.ADMIN_ROUTES),
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ROLE_ADMIN'] }
  },
  {
    path: '**',
    redirectTo: ''
  }
];
```

### 5.5 Services Layer

#### AuthService
```typescript
@Injectable({ providedIn: 'root' })
export class AuthService {
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  login(credentials: LoginRequest): Observable<AuthResponse> { }
  logout(): void { }
  refreshToken(): Observable<AuthResponse> { }
  getCurrentUser(): User | null { }
  isAuthenticated(): boolean { }
  hasRole(role: string): boolean { }
}
```

#### StudentsService
```typescript
@Injectable({ providedIn: 'root' })
export class StudentsService {
  getStudents(params: PageParams): Observable<Page<Student>> { }
  getStudent(id: number): Observable<Student> { }
  createStudent(student: CreateStudentDto): Observable<Student> { }
  updateStudent(id: number, student: UpdateStudentDto): Observable<Student> { }
  deleteStudent(id: number): Observable<void> { }
  getStudentCourses(id: number): Observable<Course[]> { }
  enrollInCourse(studentId: number, courseId: number): Observable<void> { }
  dropCourse(studentId: number, courseId: number): Observable<void> { }
}
```

### 5.6 State Management Strategy

**Option 1: Service-based (Recommended for this app)**
- Services hold state in BehaviorSubject
- Components subscribe to observables
- Simpler, less boilerplate
- Suitable for medium complexity

**Option 2: NgRx Store (If needed later)**
- Centralized state management
- Redux pattern
- Better for complex applications
- More boilerplate

### 5.7 Authentication Flow

1. User enters credentials
2. Angular sends POST to `/api/v1/auth/login`
3. Backend validates and returns JWT token
4. Angular stores token in localStorage
5. JWT Interceptor adds token to all API requests
6. Auth Guard protects routes based on authentication
7. Role Guard restricts access based on user roles

---

## 6. Migration Strategy

### 6.1 Migration Approach

**Strangler Fig Pattern** - Gradually replace JSF with Angular

**Phases:**
1. **Parallel Development** - Build Angular app alongside JSF
2. **API First** - Create REST APIs
3. **Feature by Feature** - Migrate one module at a time
4. **Incremental Deployment** - Deploy features as ready
5. **Complete Cutover** - Remove JSF when all features migrated

### 6.2 Development Workflow

```
Current State:                           Target State:
┌─────────────┐                         ┌─────────────┐
│   Browser   │                         │   Browser   │
└──────┬──────┘                         └──────┬──────┘
       │                                       │
       ├─ HTTP Request                         ├─ HTTP Request (JSON)
       │                                       │
┌──────▼──────────┐                     ┌──────▼──────────┐
│  JSF Templates  │                     │  Angular App    │
│   (.xhtml)      │                     │  (TypeScript)   │
└──────┬──────────┘                     └──────┬──────────┘
       │                                       │
       ├─ Managed Beans                        ├─ REST API Calls
       │                                       │
┌──────▼──────────┐                     ┌──────▼──────────┐
│ Spring Backend  │                     │   REST APIs     │
│   (Services)    │                     │  (Controllers)  │
└──────┬──────────┘                     └──────┬──────────┘
       │                                       │
       ├─ JPA Repositories                     ├─ Same Services
       │                                       │
┌──────▼──────────┐                     ┌──────▼──────────┐
│   H2 Database   │                     │   H2 Database   │
└─────────────────┘                     └─────────────────┘
```

### 6.3 Coexistence Strategy

During migration, both JSF and Angular can coexist:

**Option A: Path-based routing**
- JSF: `/ui/**`
- Angular: `/app/**`
- REST API: `/api/**`

**Option B: Subdomain**
- JSF: `old.studenttracker.com`
- Angular: `app.studenttracker.com`
- API: `api.studenttracker.com`

**Recommended: Option A** (simpler for development)

---

## 7. Implementation Phases

### Phase 0: Preparation (Week 1)
**Goal:** Set up infrastructure and tooling

**Tasks:**
- [ ] Create new Git branch `angular-migration`
- [ ] Set up Angular workspace with Angular CLI
- [ ] Configure build tools and CI/CD
- [ ] Set up development environments
- [ ] Install dependencies (Angular, Bootstrap, etc.)
- [ ] Create base Angular project structure
- [ ] Set up environment configurations

**Deliverables:**
- Working Angular development environment
- Project structure documented
- Build pipeline configured

### Phase 1: Backend API Layer (Week 2-3)
**Goal:** Create REST API endpoints for all features

**Tasks:**
#### Week 2: Core APIs
- [ ] Create REST controllers for:
  - [ ] Authentication (`AuthController`)
  - [ ] Students (`StudentController`)
  - [ ] Teachers (`TeacherController`)
- [ ] Implement JWT authentication
- [ ] Create DTOs (Data Transfer Objects)
- [ ] Add validation annotations
- [ ] Configure CORS for Angular

#### Week 3: Additional APIs
- [ ] Create REST controllers for:
  - [ ] Courses (`CourseController`)
  - [ ] Users (`UserController`)
  - [ ] Roles (`RoleController`)
  - [ ] Advertisements (`AdvertisementController`)
  - [ ] Contact (`ContactController`)
- [ ] Implement pagination
- [ ] Add API documentation (Swagger/OpenAPI)
- [ ] Write integration tests for all endpoints

**Deliverables:**
- Complete REST API
- API documentation (Swagger UI)
- Postman collection for testing
- 80%+ test coverage

### Phase 2: Angular Core Setup (Week 3-4)
**Goal:** Build Angular foundation

**Tasks:**
- [ ] Create core module
  - [ ] Auth service
  - [ ] HTTP interceptors (JWT, Error)
  - [ ] Auth guard
  - [ ] Role guard
- [ ] Create shared module
  - [ ] Header component
  - [ ] Footer component
  - [ ] Loading spinner
  - [ ] Confirmation dialog
  - [ ] Toast notifications
- [ ] Set up routing
- [ ] Create models/interfaces for all entities
- [ ] Configure environment variables
- [ ] Set up proxy for API calls (development)

**Deliverables:**
- Working authentication
- Routing infrastructure
- Shared components library

### Phase 3: Public Pages (Week 4)
**Goal:** Migrate public-facing pages

**Features:**
- [ ] Home page with advertisement cards
- [ ] Login page
- [ ] About page
- [ ] Contact form
- [ ] View advertisement details

**Tasks:**
- [ ] Create public module
- [ ] Implement home component
- [ ] Implement login component with form validation
- [ ] Implement contact form with validation
- [ ] Integrate with REST APIs
- [ ] Style with Bootstrap
- [ ] Add responsive design
- [ ] Test on mobile devices

**Acceptance Criteria:**
- Public can access pages without authentication
- Login redirects to dashboard on success
- Contact form submits successfully
- Advertisements display on home page

### Phase 4: Student Management (Week 5-6)
**Goal:** Complete student module

**Features:**
- [ ] Student list with pagination and sorting
- [ ] Create student form
- [ ] Update student form
- [ ] Delete with confirmation
- [ ] Student profile view
- [ ] View/manage enrolled courses
- [ ] Enroll in courses
- [ ] Drop courses

**Tasks:**
- [ ] Create students module
- [ ] Create students service
- [ ] Implement student list component
  - [ ] Data table with sorting
  - [ ] Pagination
  - [ ] Search/filter
- [ ] Implement student form component (create/edit)
  - [ ] Reactive forms
  - [ ] Validation
  - [ ] Error handling
- [ ] Implement student profile component
- [ ] Implement student courses component
  - [ ] Display enrolled courses
  - [ ] Available courses dropdown
  - [ ] Enroll/drop actions
- [ ] Add route guards for permissions
- [ ] Write unit tests
- [ ] Write E2E tests

**Acceptance Criteria:**
- ADMIN can perform all operations
- Students list loads and displays correctly
- Create/update forms validate properly
- Delete shows confirmation and removes record
- Course enrollment/drop works correctly

### Phase 5: Teacher Management (Week 6-7)
**Goal:** Complete teacher module

**Features:**
- [ ] Teacher list with pagination
- [ ] Create teacher form
- [ ] Update teacher form
- [ ] Delete with confirmation
- [ ] Teacher profile with assigned courses

**Tasks:**
- [ ] Create teachers module
- [ ] Create teachers service
- [ ] Implement teacher list component
- [ ] Implement teacher form component
- [ ] Implement teacher profile component
  - [ ] Display teacher details
  - [ ] List assigned courses
- [ ] Add validations (email format, phone)
- [ ] Write tests

**Acceptance Criteria:**
- ADMIN can manage teachers
- Forms validate email uniqueness
- Profile shows all assigned courses

### Phase 6: Course Management (Week 7-8)
**Goal:** Complete course module

**Features:**
- [ ] Course list with pagination
- [ ] Create course form
- [ ] Update course form (reassign teacher)
- [ ] Delete with confirmation
- [ ] View enrolled students

**Tasks:**
- [ ] Create courses module
- [ ] Create courses service
- [ ] Implement course list component
- [ ] Implement course form component
  - [ ] Teacher dropdown populated from API
  - [ ] Allow teacher assignment/reassignment
- [ ] Implement course details component
  - [ ] Show enrolled students
- [ ] Write tests

**Acceptance Criteria:**
- ADMIN can manage courses
- Teacher can be assigned/reassigned
- Course deletion prompts confirmation

### Phase 7: Admin Features (Week 8-9)
**Goal:** Complete admin module

**Features:**
- [ ] User management
- [ ] Advertisement management
- [ ] Contact submissions list

**Tasks:**
- [ ] Create admin module
- [ ] Implement user management component
  - [ ] List users with roles
  - [ ] Create user with role assignment
  - [ ] Display generated password
  - [ ] Delete user
- [ ] Implement advertisement management
  - [ ] List advertisements
  - [ ] Create/edit/delete advertisements
- [ ] Implement contact submissions list
  - [ ] Display all submissions
  - [ ] View details
  - [ ] Delete option
- [ ] Add ROLE_ADMIN guards
- [ ] Write tests

**Acceptance Criteria:**
- Only ADMIN can access admin features
- User creation generates and displays password
- Advertisement management fully functional
- Contact submissions viewable

### Phase 8: Dashboard & Navigation (Week 9)
**Goal:** Create role-based dashboard

**Tasks:**
- [ ] Implement dashboard component
- [ ] Role-based content display
- [ ] Quick action cards
- [ ] Statistics/metrics (optional)
- [ ] Navigation menu based on role
- [ ] Breadcrumb navigation
- [ ] Test all navigation paths

**Acceptance Criteria:**
- Dashboard displays appropriate content per role
- Navigation menu shows correct items
- All routes accessible from dashboard

### Phase 9: Polish & Enhancement (Week 10)
**Goal:** Improve UX and fix bugs

**Tasks:**
- [ ] Improve error messages
- [ ] Add loading states
- [ ] Implement toast notifications
- [ ] Add form field hints
- [ ] Improve mobile responsiveness
- [ ] Add accessibility features (ARIA labels)
- [ ] Optimize performance
- [ ] Fix any bugs found in testing
- [ ] Add analytics (optional)

### Phase 10: Testing & QA (Week 11)
**Goal:** Comprehensive testing

**Tasks:**
- [ ] Unit test coverage >80%
- [ ] Integration tests for all APIs
- [ ] E2E tests for critical flows
- [ ] Cross-browser testing
- [ ] Mobile device testing
- [ ] Performance testing
- [ ] Security testing
- [ ] Load testing (if applicable)
- [ ] User acceptance testing (UAT)

### Phase 11: Documentation (Week 11-12)
**Goal:** Complete documentation

**Tasks:**
- [ ] Update README
- [ ] API documentation (Swagger)
- [ ] Angular component documentation
- [ ] Deployment guide
- [ ] User manual
- [ ] Developer onboarding guide
- [ ] Code comments
- [ ] Architecture diagrams

### Phase 12: Deployment & Cutover (Week 12)
**Goal:** Deploy to production

**Tasks:**
- [ ] Deploy Angular build to production
- [ ] Configure production API endpoints
- [ ] Set up CDN for static assets (optional)
- [ ] Configure production database
- [ ] Set up monitoring and logging
- [ ] Create rollback plan
- [ ] Perform final smoke tests
- [ ] Redirect JSF URLs to Angular
- [ ] Remove JSF code (optional, can keep for backup)
- [ ] Monitor production for issues

---

## 8. Testing Strategy

### 8.1 Backend Testing

**Unit Tests:**
- Test service layer logic
- Mock repositories
- JUnit 5 + Mockito

**Integration Tests:**
- Test REST API endpoints
- Use MockMvc or RestAssured
- Test with H2 database

**Example:**
```java
@WebMvcTest(StudentController.class)
class StudentControllerTest {
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private StudentService studentService;
    
    @Test
    void shouldReturnStudentList() throws Exception {
        // Test implementation
    }
}
```

### 8.2 Frontend Testing

**Unit Tests (Jasmine + Karma):**
- Test component logic
- Test services
- Mock HTTP calls

**Example:**
```typescript
describe('StudentsService', () => {
  let service: StudentsService;
  let httpMock: HttpTestingController;
  
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [StudentsService]
    });
    service = TestBed.inject(StudentsService);
    httpMock = TestBed.inject(HttpTestingController);
  });
  
  it('should fetch students', () => {
    // Test implementation
  });
});
```

**E2E Tests (Cypress or Playwright):**
- Test complete user workflows
- Test authentication
- Test CRUD operations

**Example (Cypress):**
```typescript
describe('Student Management', () => {
  it('should create a new student', () => {
    cy.login('admin', 'admin123');
    cy.visit('/students/new');
    cy.get('[data-cy=firstName]').type('Jane');
    cy.get('[data-cy=lastName]').type('Doe');
    cy.get('[data-cy=email]').type('jane.doe@test.com');
    cy.get('[data-cy=submit]').click();
    cy.url().should('include', '/students');
    cy.contains('Jane Doe');
  });
});
```

### 8.3 Test Coverage Goals

- **Backend:** >80% code coverage
- **Frontend:** >70% code coverage
- **E2E:** Critical user paths covered

---

## 9. Deployment Plan

### 9.1 Development Environment

**Backend:**
- Spring Boot runs on `localhost:8080`
- H2 in-memory database
- Hot reload with Spring DevTools

**Frontend:**
- Angular dev server on `localhost:4200`
- Proxy configuration for API calls
- Hot module replacement

### 9.2 Production Deployment Options

#### Option A: Single Server Deployment
**Architecture:**
```
Nginx (Reverse Proxy)
├── /api/** → Spring Boot :8080
└── /** → Angular static files
```

**Pros:**
- Simple deployment
- Single server to manage
- Cost-effective

**Cons:**
- Scaling limited
- Single point of failure

#### Option B: Separate Deployments
**Architecture:**
```
CDN → Angular (Static files)
Load Balancer → Spring Boot (Multiple instances)
Database Server → PostgreSQL/MySQL
```

**Pros:**
- Better scalability
- Independent deployment
- CDN for faster load times

**Cons:**
- More complex
- CORS configuration needed
- Higher cost

#### Option C: Containerized (Recommended)
**Architecture:**
```
Docker Compose / Kubernetes
├── Angular Container (Nginx)
├── Spring Boot Container
└── Database Container
```

**Pros:**
- Consistent environments
- Easy scaling
- CI/CD friendly

**Docker Compose Example:**
```yaml
version: '3.8'
services:
  frontend:
    build: ./student-tracking-angular
    ports:
      - "80:80"
    depends_on:
      - backend
  
  backend:
    build: ./student-tracking-app-springboot-jsf
    ports:
      - "8080:8080"
    environment:
      - SPRING_DATASOURCE_URL=jdbc:mysql://db:3306/student_tracker
    depends_on:
      - db
  
  db:
    image: mysql:8.0
    environment:
      - MYSQL_DATABASE=student_tracker
      - MYSQL_ROOT_PASSWORD=secret
    volumes:
      - db-data:/var/lib/mysql

volumes:
  db-data:
```

### 9.3 CI/CD Pipeline

**GitHub Actions Example:**
```yaml
name: CI/CD Pipeline

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  backend-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '21'
      - name: Run tests
        run: mvn test
  
  frontend-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-node@v3
        with:
          node-version: '20'
      - name: Install dependencies
        run: npm ci
        working-directory: ./student-tracking-angular
      - name: Run tests
        run: npm test
        working-directory: ./student-tracking-angular
  
  deploy:
    needs: [backend-test, frontend-test]
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    steps:
      - name: Deploy to production
        run: |
          # Deployment commands
```

---

## 10. Risk Assessment

### 10.1 Technical Risks

| Risk | Impact | Probability | Mitigation |
|------|---------|-------------|------------|
| **API Breaking Changes** | High | Medium | Versioned APIs (/api/v1/), comprehensive testing |
| **Authentication Issues** | High | Low | Thorough security testing, JWT best practices |
| **Data Loss** | High | Low | Database backups, migration scripts tested |
| **Performance Degradation** | Medium | Medium | Load testing, optimization, caching |
| **Browser Compatibility** | Medium | Low | Cross-browser testing, polyfills |
| **Mobile Responsiveness** | Medium | Medium | Mobile-first design, testing on devices |
| **CORS Issues** | Low | Medium | Proper CORS configuration, testing |

### 10.2 Project Risks

| Risk | Impact | Probability | Mitigation |
|------|---------|-------------|------------|
| **Timeline Overrun** | Medium | Medium | Buffer time, phased rollout, MVP approach |
| **Scope Creep** | Medium | High | Strict change management, document requirements |
| **Resource Availability** | High | Low | Cross-training, documentation |
| **Inadequate Testing** | High | Medium | Automated testing, test coverage metrics |
| **User Resistance** | Low | Low | Training, gradual rollout, feedback loop |

### 10.3 Rollback Strategy

**If migration fails:**
1. Keep JSF application running during migration
2. Use feature flags to toggle between JSF/Angular
3. Database schema should support both versions
4. Maintain ability to rollback to JSF quickly
5. Monitor error rates and user feedback closely

---

## 11. Success Criteria

### 11.1 Functional Requirements
- [ ] All 24 JSF pages migrated to Angular
- [ ] All CRUD operations working
- [ ] Authentication and authorization functioning
- [ ] Role-based access control enforced
- [ ] No data loss during migration

### 11.2 Technical Requirements
- [ ] API response time <500ms (95th percentile)
- [ ] Frontend initial load <3 seconds
- [ ] Test coverage >70%
- [ ] Zero security vulnerabilities (high/critical)
- [ ] Mobile responsive (all screen sizes)
- [ ] Cross-browser compatible (Chrome, Firefox, Safari, Edge)

### 11.3 User Experience
- [ ] Improved page load times vs JSF
- [ ] Intuitive navigation
- [ ] Consistent UI/UX across all pages
- [ ] Accessible (WCAG 2.1 Level AA)
- [ ] Positive user feedback (>80% satisfaction)

---

## 12. Post-Migration Activities

### 12.1 Monitoring
- Set up application monitoring (e.g., New Relic, Datadog)
- Configure alerts for errors and performance issues
- Monitor API usage and response times
- Track user behavior with analytics

### 12.2 Optimization
- Implement lazy loading for modules
- Add HTTP caching headers
- Optimize images and assets
- Consider server-side rendering (SSR) for SEO

### 12.3 Future Enhancements
- Progressive Web App (PWA) capabilities
- Offline support
- Push notifications
- Real-time updates with WebSockets
- Mobile app (React Native/Flutter)
- Advanced reporting and analytics
- Export functionality (PDF, Excel)
- Email notifications
- File upload capabilities

---

## 13. Conclusion

This migration from JSF to Angular represents a significant modernization effort that will:

1. **Improve User Experience** - Modern, responsive UI
2. **Enable API Integration** - RESTful APIs for future integrations
3. **Enhance Maintainability** - Clear separation of concerns
4. **Support Scalability** - Microservices-ready architecture
5. **Future-proof Application** - Modern tech stack

**Estimated Timeline:** 12 weeks  
**Team Required:** 2-3 developers (1 backend, 1-2 frontend)  
**Budget Considerations:** Development time, testing, hosting

**Next Steps:**
1. Review and approve this migration plan
2. Set up development environment (Phase 0)
3. Begin backend API development (Phase 1)
4. Start weekly progress reviews
5. Begin user training during Phase 10

---

**Document Version:** 1.0  
**Last Updated:** December 19, 2025  
**Owner:** Development Team  
**Approved By:** [Pending]
