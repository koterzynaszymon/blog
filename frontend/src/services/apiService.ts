import axios, {
  AxiosInstance,
  AxiosResponse,
  InternalAxiosRequestConfig,
  AxiosError,
} from "axios";

// Types
export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  name: string;
}

export interface AuthResponse {
  token: string;
  expiresIn: number;
  id: string;
  name: string;
  email: string;
  role: string;
}

export interface Category {
  id: string;
  name: string;
  postCount?: number;
}

export interface Tag {
  id: string;
  name: string;
  postCount?: number;
}

export interface Post {
  id: string;
  title: string;
  content: string;
  author?: {
    id: string;
    name: string;
    followersCount?: number;
  };
  category: Category;
  tags: Tag[];
  readingTime?: number;
  createdAt: string;
  updatedAt: string;
  status?: PostStatus;
  likesCount?: number;
  isLiked?: boolean;
}

export interface LikeStatus {
  postId: string;
  likesCount: number;
  isLiked: boolean;
}

export interface CreatePostRequest {
  title: string;
  content: string;
  categoryId: string;
  tagIds: string[];
  status: PostStatus;
}

export interface UpdatePostRequest extends CreatePostRequest {
  id: string;
}

export interface PostsPage {
  content: Post[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
  first: boolean;
}

export interface UserDto {
  id: string;
  name: string;
  email: string;
  role: string;
}

export interface UserProfile {
  id: string;
  name: string;
  email: string;
  role: string;
  followersCount: number;
  followingCount: number;
  isFollowing: boolean;
}

export interface Comment {
  id: string;
  content: string;
  author: {
    id: string;
    name: string;
  };
  createdAt: string;
}

export interface ApiError {
  status: number;
  message: string;
  errors?: Array<{
    field: string;
    message: string;
  }>;
}

export enum PostStatus {
  DRAFT = "DRAFT",
  PUBLISHED = "PUBLISHED",
}

class ApiService {
  private api: AxiosInstance;
  private static instance: ApiService;

  private constructor() {
    this.api = axios.create({
      baseURL: "/api/v1",
      headers: {
        "Content-Type": "application/json",
      },
    });

    // Add request interceptor for authentication
    this.api.interceptors.request.use(
      (config: InternalAxiosRequestConfig) => {
        const token = localStorage.getItem("token");
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
      },
      (error: AxiosError) => {
        return Promise.reject(error);
      }
    );

    // Add response interceptor for error handling
    this.api.interceptors.response.use(
      (response: AxiosResponse) => response,
      (error: AxiosError) => {
        // Don't redirect to login for auth endpoints (login/register) - let them handle their own errors
        const isAuthEndpoint = error.config?.url?.includes('/auth/');
        
        if (error.response?.status === 401 && !isAuthEndpoint) {
          localStorage.removeItem("token");
          window.location.href = "/login";
        }
        return Promise.reject(this.handleError(error));
      }
    );
  }

  public static getInstance(): ApiService {
    if (!ApiService.instance) {
      ApiService.instance = new ApiService();
    }
    return ApiService.instance;
  }

  private handleError(error: AxiosError): ApiError {
    if (error.response?.data) {
      return error.response.data as ApiError;
    }
    return {
      status: 500,
      message: "An unexpected error occurred",
    };
  }

  // Auth endpoints
  public async login(credentials: LoginRequest): Promise<AuthResponse> {
    const response: AxiosResponse<AuthResponse> = await this.api.post(
      "/auth/login",
      credentials
    );
    localStorage.setItem("token", response.data.token);
    return response.data;
  }

  public async register(data: RegisterRequest): Promise<AuthResponse> {
    const response: AxiosResponse<AuthResponse> = await this.api.post(
      "/auth/register",
      data
    );
    localStorage.setItem("token", response.data.token);
    return response.data;
  }

  public logout(): void {
    localStorage.removeItem("token");
  }

  // User endpoints
  public async getProfile(): Promise<{
    id: string;
    name: string;
    email: string;
    role: string;
  }> {
    const response = await this.api.get("/users/me");
    return response.data;
  }

  public async updateProfile(data: {
    name: string;
  }): Promise<{ id: string; name: string; email: string; role: string }> {
    const response = await this.api.put("/users/me", data);
    return response.data;
  }

  // Admin user management endpoints
  public async getUsers(search?: string): Promise<UserDto[]> {
    const response = await this.api.get("/users", {
      params: search ? { search } : undefined,
    });
    return response.data;
  }

  public async updateUser(
    id: string,
    data: { name: string }
  ): Promise<UserDto> {
    const response = await this.api.put(`/users/${id}`, data);
    return response.data;
  }

  public async deleteUser(id: string): Promise<void> {
    await this.api.delete(`/users/${id}`);
  }

  // Posts endpoints
  public async getPosts(params: {
    categoryId?: string;
    tagId?: string;
    page?: number;
    size?: number;
  }): Promise<PostsPage> {
    const response: AxiosResponse<PostsPage> = await this.api.get("/posts", {
      params,
    });
    return response.data;
  }

  public async getPost(id: string): Promise<Post> {
    const response: AxiosResponse<Post> = await this.api.get(`/posts/${id}`);
    return response.data;
  }

  public async createPost(post: CreatePostRequest): Promise<Post> {
    const response: AxiosResponse<Post> = await this.api.post("/posts", post);
    return response.data;
  }

  public async updatePost(id: string, post: UpdatePostRequest): Promise<Post> {
    const response: AxiosResponse<Post> = await this.api.put(
      `/posts/${id}`,
      post
    );
    return response.data;
  }

  public async deletePost(id: string): Promise<void> {
    await this.api.delete(`/posts/${id}`);
  }

  public async getDrafts(params: {
    page?: number;
    size?: number;
    sort?: string;
  }): Promise<Post[]> {
    const response: AxiosResponse<Post[]> = await this.api.get(
      "/posts/drafts",
      { params }
    );
    return response.data;
  }

  // Categories endpoints
  public async getCategories(): Promise<Category[]> {
    const response: AxiosResponse<Category[]> = await this.api.get(
      "/categories"
    );
    return response.data;
  }

  public async createCategory(name: string): Promise<Category> {
    const response: AxiosResponse<Category> = await this.api.post(
      "/categories",
      { name }
    );
    return response.data;
  }

  public async updateCategory(id: string, name: string): Promise<Category> {
    const response: AxiosResponse<Category> = await this.api.put(
      `/categories/${id}`,
      { id, name }
    );
    return response.data;
  }

  public async deleteCategory(id: string): Promise<void> {
    await this.api.delete(`/categories/${id}`);
  }

  // Tags endpoints
  public async getTags(): Promise<Tag[]> {
    const response: AxiosResponse<Tag[]> = await this.api.get("/tags");
    return response.data;
  }

  public async createTags(names: string[]): Promise<Tag[]> {
    const response: AxiosResponse<Tag[]> = await this.api.post("/tags", {
      names,
    });
    return response.data;
  }

  public async updateTag(id: string, name: string): Promise<Tag> {
    const response: AxiosResponse<Tag> = await this.api.put(`/tags/${id}`, {
      id,
      name,
    });
    return response.data;
  }

  public async deleteTag(id: string): Promise<void> {
    await this.api.delete(`/tags/${id}`);
  }

  // Comments endpoints
  public async getComments(postId: string): Promise<Comment[]> {
    const response: AxiosResponse<Comment[]> = await this.api.get(
      `/posts/${postId}/comments`
    );
    return response.data;
  }

  public async createComment(
    postId: string,
    content: string
  ): Promise<Comment> {
    const response: AxiosResponse<Comment> = await this.api.post(
      `/posts/${postId}/comments`,
      { content }
    );
    return response.data;
  }

  public async updateComment(
    postId: string,
    commentId: string,
    content: string
  ): Promise<Comment> {
    const response: AxiosResponse<Comment> = await this.api.put(
      `/posts/${postId}/comments/${commentId}`,
      { content }
    );
    return response.data;
  }

  public async deleteComment(postId: string, commentId: string): Promise<void> {
    await this.api.delete(`/posts/${postId}/comments/${commentId}`);
  }

  // Follow endpoints
  public async followUser(userId: string): Promise<void> {
    await this.api.post(`/follows/${userId}`);
  }

  public async unfollowUser(userId: string): Promise<void> {
    await this.api.delete(`/follows/${userId}`);
  }

  public async isFollowing(userId: string): Promise<boolean> {
    const response = await this.api.get(`/follows/check/${userId}`);
    return response.data;
  }

  public async getUserProfile(userId: string): Promise<UserProfile> {
    const response: AxiosResponse<UserProfile> = await this.api.get(
      `/follows/user-profile/${userId}`
    );
    return response.data;
  }

  public async getMyFollowing(): Promise<UserDto[]> {
    const response: AxiosResponse<UserDto[]> = await this.api.get(
      "/follows/following"
    );
    return response.data;
  }

  public async getMyFollowers(): Promise<UserDto[]> {
    const response: AxiosResponse<UserDto[]> = await this.api.get(
      "/follows/followers"
    );
    return response.data;
  }

  public async getUserFollowing(userId: string): Promise<UserDto[]> {
    const response: AxiosResponse<UserDto[]> = await this.api.get(
      `/follows/${userId}/following`
    );
    return response.data;
  }

  public async getUserFollowers(userId: string): Promise<UserDto[]> {
    const response: AxiosResponse<UserDto[]> = await this.api.get(
      `/follows/${userId}/followers`
    );
    return response.data;
  }

  // Like endpoints
  public async getLikeStatus(postId: string): Promise<LikeStatus> {
    const response: AxiosResponse<LikeStatus> = await this.api.get(
      `/posts/${postId}/likes`
    );
    return response.data;
  }

  public async likePost(postId: string): Promise<LikeStatus> {
    const response: AxiosResponse<LikeStatus> = await this.api.post(
      `/posts/${postId}/likes`
    );
    return response.data;
  }

  public async unlikePost(postId: string): Promise<LikeStatus> {
    const response: AxiosResponse<LikeStatus> = await this.api.delete(
      `/posts/${postId}/likes`
    );
    return response.data;
  }
}

// Export a singleton instance
export const apiService = ApiService.getInstance();
