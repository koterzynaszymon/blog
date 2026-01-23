import React, { useEffect, useState } from "react";
import { Card, CardHeader, CardBody, Tabs, Tab } from "@nextui-org/react";
import { apiService, Post, Category, Tag } from "../services/apiService";
import PostList from "../components/PostList";

const HomePage: React.FC = () => {
  const [posts, setPosts] = useState<Post[] | null>(null);
  const [categories, setCategories] = useState<Category[]>([]);
  const [tags, setTags] = useState<Tag[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [selectedCategory, setSelectedCategory] = useState<string | undefined>(
    undefined,
  );
  const [selectedTag, setSelectedTag] = useState<string | undefined>(undefined);

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        const [postsResponse, categoriesResponse, tagsResponse] =
          await Promise.all([
            apiService.getPosts({
              categoryId:
                selectedCategory != undefined ? selectedCategory : undefined,
              tagId: selectedTag || undefined,
              page: page - 1, // Backend uses 0-based pagination
              size: 5,
            }),
            apiService.getCategories(),
            apiService.getTags(),
          ]);

        setPosts(postsResponse.content);
        setTotalPages(postsResponse.totalPages);
        setCategories(categoriesResponse);
        setTags(tagsResponse);
        setError(null);
      } catch (err) {
        setError("Failed to load content. Please try again later.");
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [page, selectedCategory, selectedTag]);

  const handleCategoryChange = (categoryId: string | undefined) => {
    if ("all" === categoryId) {
      setSelectedCategory(undefined);
    } else {
      setSelectedCategory(categoryId);
    }
    setPage(1); // Reset to first page on category change
  };

  const handleTagChange = (tagId: string | undefined) => {
    setSelectedTag(selectedTag === tagId ? undefined : tagId);
    setPage(1); // Reset to first page on tag change
  };

  return (
    <div className="max-w-6xl mx-auto px-4 space-y-6">
      {/* Hero Section */}
      <div className="relative overflow-hidden rounded-2xl bg-gradient-to-br from-indigo-600 via-purple-600 to-pink-500 p-8 mb-6">
        <div className="absolute inset-0 bg-black/10" />
        <div className="relative z-10">
          <h1 className="text-4xl font-bold text-white mb-3">
            Welcome to the Blog
          </h1>
          <p className="text-white/90 text-lg max-w-2xl">
            Discover stories, insights, and ideas from writers on any topic that
            matters to you.
          </p>
        </div>
        <div className="absolute -right-10 -bottom-10 w-40 h-40 bg-white/10 rounded-full blur-3xl" />
        <div className="absolute -left-10 -top-10 w-32 h-32 bg-white/10 rounded-full blur-2xl" />
      </div>

      <Card className="mb-6 px-2">
        <CardHeader>
          <h2 className="text-2xl font-bold">Browse Posts</h2>
        </CardHeader>
        <CardBody>
          <div className="flex flex-col gap-4">
            <Tabs
              selectedKey={selectedCategory}
              onSelectionChange={(key) => {
                handleCategoryChange(key as string);
              }}
              variant="underlined"
              classNames={{
                tabList: "gap-6",
                cursor: "w-full bg-primary",
              }}
            >
              <Tab key="all" title="All Posts" />
              {categories.map((category) => (
                <Tab key={category.id} title={category.name} />
              ))}
            </Tabs>

            {tags.length > 0 && (
              <div className="flex gap-2 flex-wrap">
                {tags.map((tag) => (
                  <button
                    key={tag.id}
                    onClick={() => handleTagChange(tag.id)}
                    aria-pressed={selectedTag === tag.id}
                    className={`px-4 py-1.5 rounded-full text-sm font-medium transition-all duration-200 ${
                      selectedTag === tag.id
                        ? "bg-primary text-white shadow-md scale-105"
                        : "bg-default-100 hover:bg-default-200 hover:scale-102"
                    }`}
                  >
                    #{tag.name}
                  </button>
                ))}
              </div>
            )}
          </div>
        </CardBody>
      </Card>

      <PostList
        posts={posts}
        loading={loading}
        error={error}
        page={page}
        totalPages={totalPages}
        onPageChange={setPage}
      />
    </div>
  );
};

export default HomePage;
