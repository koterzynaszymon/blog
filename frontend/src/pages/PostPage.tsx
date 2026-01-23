import React, { useEffect, useState, useCallback } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import DOMPurify from "dompurify";
import {
  Card,
  CardHeader,
  CardBody,
  CardFooter,
  Chip,
  Button,
  Divider,
  Avatar,
  Textarea,
  Progress,
} from "@nextui-org/react";
import {
  Calendar,
  Clock,
  Tag,
  Edit,
  Trash,
  ArrowLeft,
  Share,
  MessageCircle,
  Send,
  Users,
  Heart,
} from "lucide-react";
import { apiService, Post, Comment, LikeStatus } from "../services/apiService";

interface PostPageProps {
  isAuthenticated?: boolean;
  currentUserId?: string;
  userRole?: string;
}

const PostPage: React.FC<PostPageProps> = ({
  isAuthenticated,
  currentUserId,
  userRole,
}) => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [post, setPost] = useState<Post | undefined>(undefined);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);
  const [readingProgress, setReadingProgress] = useState(0);

  // Like state
  const [likeStatus, setLikeStatus] = useState<LikeStatus | null>(null);
  const [isLiking, setIsLiking] = useState(false);

  // Comments state
  const [comments, setComments] = useState<Comment[]>([]);
  const [commentsLoading, setCommentsLoading] = useState(false);
  const [newComment, setNewComment] = useState("");
  const [isSubmittingComment, setIsSubmittingComment] = useState(false);
  const [editingCommentId, setEditingCommentId] = useState<string | null>(null);
  const [editingContent, setEditingContent] = useState("");

  // Reading progress tracker
  const handleScroll = useCallback(() => {
    const totalHeight =
      document.documentElement.scrollHeight - window.innerHeight;
    const progress = (window.scrollY / totalHeight) * 100;
    setReadingProgress(Math.min(100, Math.max(0, progress)));
  }, []);

  useEffect(() => {
    window.addEventListener("scroll", handleScroll);
    return () => window.removeEventListener("scroll", handleScroll);
  }, [handleScroll]);

  useEffect(() => {
    const fetchPost = async () => {
      try {
        setLoading(true);
        if (!id) throw new Error("Post ID is required");
        const fetchedPost = await apiService.getPost(id);
        setPost(fetchedPost);
        setError(null);
      } catch (err) {
        setError("Failed to load the post. Please try again later.");
      } finally {
        setLoading(false);
      }
    };

    fetchPost();
  }, [id]);

  // Fetch comments
  useEffect(() => {
    const fetchComments = async () => {
      if (!id) return;
      try {
        setCommentsLoading(true);
        const fetchedComments = await apiService.getComments(id);
        setComments(fetchedComments);
      } catch (err) {
        console.error("Failed to load comments");
      } finally {
        setCommentsLoading(false);
      }
    };

    if (post) {
      fetchComments();
    }
  }, [id, post]);

  // Fetch like status
  useEffect(() => {
    const fetchLikeStatus = async () => {
      if (!id) return;
      try {
        const status = await apiService.getLikeStatus(id);
        setLikeStatus(status);
      } catch (err) {
        console.error("Failed to load like status");
      }
    };

    if (post) {
      fetchLikeStatus();
    }
  }, [id, post]);

  const handleToggleLike = async () => {
    if (!id || !isAuthenticated || isLiking) return;

    try {
      setIsLiking(true);
      if (likeStatus?.isLiked) {
        const status = await apiService.unlikePost(id);
        setLikeStatus(status);
      } else {
        const status = await apiService.likePost(id);
        setLikeStatus(status);
      }
    } catch (err) {
      setError("Failed to update like. Please try again.");
    } finally {
      setIsLiking(false);
    }
  };

  const handleSubmitComment = async () => {
    if (!id || !newComment.trim()) return;

    try {
      setIsSubmittingComment(true);
      const comment = await apiService.createComment(id, newComment.trim());
      setComments([comment, ...comments]);
      setNewComment("");
    } catch (err) {
      setError("Failed to post comment. Please try again.");
    } finally {
      setIsSubmittingComment(false);
    }
  };

  const handleEditComment = async (commentId: string) => {
    if (!id || !editingContent.trim()) return;

    try {
      const updatedComment = await apiService.updateComment(
        id,
        commentId,
        editingContent.trim(),
      );
      setComments(
        comments.map((c) => (c.id === commentId ? updatedComment : c)),
      );
      setEditingCommentId(null);
      setEditingContent("");
    } catch (err) {
      setError("Failed to update comment. Please try again.");
    }
  };

  const handleDeleteComment = async (commentId: string) => {
    if (!id || !window.confirm("Are you sure you want to delete this comment?"))
      return;

    try {
      await apiService.deleteComment(id, commentId);
      setComments(comments.filter((c) => c.id !== commentId));
    } catch (err) {
      setError("Failed to delete comment. Please try again.");
    }
  };

  const startEditingComment = (comment: Comment) => {
    setEditingCommentId(comment.id);
    setEditingContent(comment.content);
  };

  const cancelEditing = () => {
    setEditingCommentId(null);
    setEditingContent("");
  };

  const handleDelete = async () => {
    if (
      !post ||
      !window.confirm("Are you sure you want to delete this post?")
    ) {
      return;
    }

    try {
      setIsDeleting(true);
      await apiService.deletePost(post.id);
      navigate("/");
    } catch (err) {
      setError("Failed to delete the post. Please try again later.");
      setIsDeleting(false);
    }
  };

  const handleShare = async () => {
    try {
      await navigator.share({
        title: post?.title,
        text: post?.content.substring(0, 100) + "...",
        url: window.location.href,
      });
    } catch (err) {
      // Fallback to copying URL
      navigator.clipboard.writeText(window.location.href);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("en-US", {
      year: "numeric",
      month: "long",
      day: "numeric",
    });
  };

  const createSanitizedHTML = (content: string) => {
    return {
      __html: DOMPurify.sanitize(content, {
        ALLOWED_TAGS: ["p", "strong", "em", "br"],
        ALLOWED_ATTR: [],
      }),
    };
  };

  if (loading) {
    return (
      <div className="max-w-4xl mx-auto px-4">
        <Card className="w-full animate-pulse">
          <CardBody>
            <div className="h-8 bg-default-200 rounded w-3/4 mb-4"></div>
            <div className="space-y-3">
              <div className="h-4 bg-default-200 rounded w-full"></div>
              <div className="h-4 bg-default-200 rounded w-full"></div>
              <div className="h-4 bg-default-200 rounded w-2/3"></div>
            </div>
          </CardBody>
        </Card>
      </div>
    );
  }

  if (error || !post) {
    return (
      <div className="max-w-4xl mx-auto px-4">
        <Card>
          <CardBody>
            <p className="text-danger">{error || "Post not found"}</p>
            <Button
              as={Link}
              to="/"
              color="primary"
              variant="flat"
              startContent={<ArrowLeft size={16} />}
              className="mt-4"
            >
              Back to Home
            </Button>
          </CardBody>
        </Card>
      </div>
    );
  }

  return (
    <>
      {/* Reading Progress Bar */}
      <div className="fixed top-0 left-0 right-0 z-50">
        <Progress
          aria-label="Reading progress"
          size="sm"
          value={readingProgress}
          classNames={{
            base: "h-1",
            indicator: "bg-gradient-to-r from-indigo-500 to-purple-500",
          }}
        />
      </div>

      <div className="max-w-4xl mx-auto px-4">
        <Card className="w-full">
          <CardHeader className="flex flex-col items-start gap-3">
            <div className="flex justify-between w-full">
              <Button
                as={Link}
                to="/"
                variant="flat"
                startContent={<ArrowLeft size={16} />}
                size="sm"
              >
                Back to Posts
              </Button>
              <div className="flex gap-2">
                {isAuthenticated && currentUserId === post.author?.id && (
                  <Button
                    as={Link}
                    to={`/posts/${post.id}/edit`}
                    color="primary"
                    variant="flat"
                    startContent={<Edit size={16} />}
                    size="sm"
                  >
                    Edit
                  </Button>
                )}
                {isAuthenticated &&
                  (userRole === "ADMIN" ||
                    currentUserId === post.author?.id) && (
                    <Button
                      color="danger"
                      variant="flat"
                      startContent={<Trash size={16} />}
                      onClick={handleDelete}
                      isLoading={isDeleting}
                      size="sm"
                    >
                      Delete
                    </Button>
                  )}
                <Button
                  variant="flat"
                  startContent={<Share size={16} />}
                  onClick={handleShare}
                  size="sm"
                >
                  Share
                </Button>
              </div>
            </div>
            <h1 className="text-3xl font-bold">{post.title}</h1>
            <div className="flex items-center gap-4">
              <div
                className="flex items-center gap-2 cursor-pointer hover:opacity-80"
                onClick={() =>
                  post.author?.id && navigate(`/user/${post.author.id}`)
                }
              >
                <Avatar name={post.author?.name} size="sm" />
                <span className="text-default-600 hover:text-primary">
                  {post.author?.name}
                </span>
                {post.author?.followersCount !== undefined && (
                  <span className="flex items-center gap-1 text-small text-default-400">
                    <Users size={14} />
                    {post.author.followersCount} followers
                  </span>
                )}
              </div>
              <div className="flex items-center gap-2 text-default-500">
                <Calendar size={16} />
                <span>{formatDate(post.createdAt)}</span>
              </div>
              <div className="flex items-center gap-2 text-default-500">
                <Clock size={16} />
                <span>{post.readingTime} min read</span>
              </div>
            </div>
          </CardHeader>

          <Divider />

          <CardBody>
            <div
              className="prose max-w-none"
              dangerouslySetInnerHTML={createSanitizedHTML(post.content)}
            />
          </CardBody>

          <CardFooter className="flex flex-col items-start gap-4">
            <Divider />

            {/* Like Button */}
            <div className="flex items-center gap-4 w-full">
              <Button
                variant={likeStatus?.isLiked ? "solid" : "flat"}
                color={likeStatus?.isLiked ? "danger" : "default"}
                startContent={
                  <Heart
                    size={18}
                    fill={likeStatus?.isLiked ? "currentColor" : "none"}
                    className={likeStatus?.isLiked ? "text-white" : ""}
                  />
                }
                onClick={handleToggleLike}
                isLoading={isLiking}
                isDisabled={!isAuthenticated}
                aria-label={
                  likeStatus?.isLiked ? "Unlike this post" : "Like this post"
                }
              >
                {likeStatus?.likesCount ?? 0}{" "}
                {(likeStatus?.likesCount ?? 0) === 1 ? "Like" : "Likes"}
              </Button>
              {!isAuthenticated && (
                <span className="text-small text-default-400">
                  <Link to="/login" className="text-primary hover:underline">
                    Sign in
                  </Link>{" "}
                  to like this post
                </span>
              )}
            </div>

            <div className="flex flex-wrap gap-2">
              <Chip color="primary" variant="flat">
                {post.category.name}
              </Chip>
              {post.tags.map((tag) => (
                <Chip
                  key={tag.id}
                  variant="flat"
                  startContent={<Tag size={14} />}
                >
                  {tag.name}
                </Chip>
              ))}
            </div>
          </CardFooter>
        </Card>

        {/* Comments Section */}
        <Card className="w-full mt-6">
          <CardHeader className="flex gap-3">
            <MessageCircle size={24} />
            <h2 className="text-xl font-bold">Comments ({comments.length})</h2>
          </CardHeader>

          <CardBody className="space-y-6">
            {/* New Comment Form */}
            {isAuthenticated ? (
              <div className="flex gap-3">
                <Avatar name={currentUserId ? "You" : undefined} size="sm" />
                <div className="flex-1 space-y-2">
                  <label htmlFor="new-comment" className="sr-only">
                    Write a comment
                  </label>
                  <Textarea
                    id="new-comment"
                    aria-label="Write a comment"
                    placeholder="Write a comment..."
                    value={newComment}
                    onChange={(e) => setNewComment(e.target.value)}
                    minRows={2}
                  />
                  <div className="flex justify-end">
                    <Button
                      color="primary"
                      size="sm"
                      startContent={<Send size={16} />}
                      onClick={handleSubmitComment}
                      isLoading={isSubmittingComment}
                      isDisabled={!newComment.trim()}
                    >
                      Post Comment
                    </Button>
                  </div>
                </div>
              </div>
            ) : (
              <div className="text-center py-4 text-default-500">
                <Link to="/login" className="text-primary hover:underline">
                  Log in
                </Link>{" "}
                to leave a comment
              </div>
            )}

            <Divider />

            {/* Comments List */}
            {commentsLoading ? (
              <div className="space-y-4">
                {[...Array(3)].map((_, i) => (
                  <div key={i} className="animate-pulse flex gap-3">
                    <div className="w-8 h-8 bg-default-200 rounded-full"></div>
                    <div className="flex-1 space-y-2">
                      <div className="h-4 bg-default-200 rounded w-1/4"></div>
                      <div className="h-4 bg-default-200 rounded w-full"></div>
                    </div>
                  </div>
                ))}
              </div>
            ) : comments.length === 0 ? (
              <div className="text-center py-8 text-default-500">
                No comments yet. Be the first to comment!
              </div>
            ) : (
              <div className="space-y-4">
                {comments.map((comment) => (
                  <div key={comment.id} className="flex gap-3">
                    <Avatar name={comment.author.name} size="sm" />
                    <div className="flex-1">
                      <div className="flex items-center gap-2">
                        <span className="font-semibold">
                          {comment.author.name}
                        </span>
                        <span className="text-small text-default-400">
                          {formatDate(comment.createdAt)}
                        </span>
                      </div>

                      {editingCommentId === comment.id ? (
                        <div className="mt-2 space-y-2">
                          <label
                            htmlFor={`edit-comment-${comment.id}`}
                            className="sr-only"
                          >
                            Edit your comment
                          </label>
                          <Textarea
                            id={`edit-comment-${comment.id}`}
                            aria-label="Edit your comment"
                            value={editingContent}
                            onChange={(e) => setEditingContent(e.target.value)}
                            minRows={2}
                          />
                          <div className="flex gap-2">
                            <Button
                              size="sm"
                              color="primary"
                              onClick={() => handleEditComment(comment.id)}
                            >
                              Save
                            </Button>
                            <Button
                              size="sm"
                              variant="flat"
                              onClick={cancelEditing}
                            >
                              Cancel
                            </Button>
                          </div>
                        </div>
                      ) : (
                        <>
                          <p className="mt-1 text-default-700">
                            {comment.content}
                          </p>
                          {isAuthenticated &&
                            (currentUserId === comment.author.id ||
                              userRole === "ADMIN") && (
                              <div className="flex gap-2 mt-2">
                                {currentUserId === comment.author.id && (
                                  <Button
                                    size="sm"
                                    variant="light"
                                    startContent={<Edit size={14} />}
                                    onClick={() => startEditingComment(comment)}
                                  >
                                    Edit
                                  </Button>
                                )}
                                <Button
                                  size="sm"
                                  variant="light"
                                  color="danger"
                                  startContent={<Trash size={14} />}
                                  onClick={() =>
                                    handleDeleteComment(comment.id)
                                  }
                                >
                                  Delete
                                </Button>
                              </div>
                            )}
                        </>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </CardBody>
        </Card>
      </div>
    </>
  );
};

export default PostPage;
