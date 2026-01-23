import React from "react";
import { useNavigate } from "react-router-dom";
import {
  Card,
  CardBody,
  CardFooter,
  CardHeader,
  Chip,
  Pagination,
} from "@nextui-org/react";
import { Post } from "../services/apiService";
import { Calendar, Clock, Tag, Users } from "lucide-react";
import DOMPurify from "dompurify";

interface PostListProps {
  posts: Post[] | null;
  loading: boolean;
  error: string | null;
  page: number;
  totalPages: number;
  onPageChange: (page: number) => void;
}

const PostList: React.FC<PostListProps> = ({
  posts,
  loading,
  error,
  page,
  totalPages,
  onPageChange,
}) => {
  const navigate = useNavigate();

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("en-US", {
      year: "numeric",
      month: "long",
      day: "numeric",
    });
  };

  const createExcerpt = (content: string) => {
    // First sanitize the HTML
    const sanitizedContent = DOMPurify.sanitize(content, {
      ALLOWED_TAGS: ["p", "strong", "em", "br"],
      ALLOWED_ATTR: [],
    });

    // Create a temporary div to parse the HTML
    const tempDiv = document.createElement("div");
    tempDiv.innerHTML = sanitizedContent;

    // Get the text content and limit it
    let textContent = tempDiv.textContent || tempDiv.innerText || "";
    textContent = textContent.trim();

    // Limit to roughly 200 characters, ending at the last complete word
    if (textContent.length > 200) {
      textContent =
        textContent.substring(0, 200).split(" ").slice(0, -1).join(" ") + "...";
    }

    return textContent;
  };

  if (error) {
    return (
      <div
        className="flex flex-col items-center justify-center py-12 text-center"
        role="alert"
      >
        <div className="w-16 h-16 rounded-full bg-red-100 flex items-center justify-center mb-4">
          <span className="text-2xl">⚠️</span>
        </div>
        <h3 className="text-xl font-semibold text-red-700 mb-2">
          Something went wrong
        </h3>
        <p className="text-red-600 max-w-md">{error}</p>
      </div>
    );
  }

  const navToPostPage = (post: Post) => {
    navigate(`/posts/${post.id}`);
  };

  return (
    <div className="w-full space-y-6">
      {/* <div className="flex justify-end mb-4">
        <Select
          label="Sort by"
          selectedKeys={[sortBy]}
          className="max-w-xs"
          onChange={(e) => onSortChange(e.target.value)}
        >
          {sortOptions.map((option) => (
            <SelectItem key={option.value} value={option.value}>
              {option.label}
            </SelectItem>
          ))}
        </Select>
      </div> */}

      {loading ? (
        <div className="space-y-4">
          {[...Array(3)].map((_, index) => (
            <Card key={index} className="w-full animate-pulse">
              <CardBody>
                <div className="h-4 bg-gray-200 rounded w-3/4 mb-4"></div>
                <div className="h-4 bg-gray-200 rounded w-1/2"></div>
              </CardBody>
            </Card>
          ))}
        </div>
      ) : posts && posts.length === 0 ? (
        <div className="flex flex-col items-center justify-center py-16 text-center">
          <div className="w-16 h-16 rounded-full bg-default-100 flex items-center justify-center mb-4">
            <Calendar size={32} className="text-default-400" />
          </div>
          <h3 className="text-xl font-semibold text-default-700 mb-2">
            No posts found
          </h3>
          <p className="text-default-500 max-w-md">
            There are no posts matching your current filters. Try selecting a
            different category or tag.
          </p>
        </div>
      ) : (
        <>
          <div className="space-y-4">
            {posts?.map((post) => (
              <Card
                key={post.id}
                className="w-full p-2 transition-all duration-200 hover:shadow-lg hover:-translate-y-1"
                isPressable={true}
                onPress={() => navToPostPage(post)}
              >
                <CardHeader className="flex-col items-start">
                  <h2 className="text-xl font-bold text-left">{post.title}</h2>
                  <div className="flex items-center gap-2">
                    <p
                      className="text-small text-default-500 hover:text-primary cursor-pointer"
                      onClick={(e) => {
                        e.stopPropagation();
                        if (post.author?.id) {
                          navigate(`/user/${post.author.id}`);
                        }
                      }}
                    >
                      by {post.author?.name?.trim() || "Unknown"}
                    </p>
                    {post.author?.followersCount !== undefined && (
                      <span className="flex items-center gap-1 text-tiny text-default-400">
                        <Users size={12} />
                        {post.author.followersCount}
                      </span>
                    )}
                  </div>
                </CardHeader>
                <CardBody>
                  <p className="line-clamp-3">{createExcerpt(post.content)}</p>
                </CardBody>
                <CardFooter className="flex flex-wrap gap-3">
                  <div className="flex items-center gap-1 text-small text-default-500">
                    <Calendar size={16} />
                    {formatDate(post.createdAt)}
                  </div>
                  <div className="flex items-center gap-1 text-small text-default-500">
                    <Clock size={16} />
                    {post.readingTime} min read
                  </div>
                  <div className="flex flex-wrap gap-2">
                    <Chip className="bg-primary-100 text-primary">
                      {post.category.name}
                    </Chip>
                    {post.tags.map((tag) => (
                      <Chip
                        key={tag.id}
                        className="bg-default-100"
                        startContent={<Tag size={14} />}
                      >
                        {tag.name}
                      </Chip>
                    ))}
                  </div>
                </CardFooter>
              </Card>
            ))}
          </div>

          {totalPages > 1 && (
            <div className="flex justify-center mt-6">
              <Pagination
                total={totalPages}
                page={page}
                onChange={onPageChange}
                showControls
              />
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default PostList;
