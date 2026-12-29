import axios from "axios";

const API = axios.create({
  baseURL: "http://localhost:8080/api/students",
  headers: { "Content-Type": "application/json" },
});

export const getAllStudents = () => API.get("");
export const getStudentById = (id) => API.get(`/${id}`);
export const createStudent = (student) => API.post("", student);
export const updateStudent = (id, student) => API.put(`/${id}`, student);
export const deleteStudent = (id) => API.delete(`/${id}`);
