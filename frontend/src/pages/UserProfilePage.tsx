import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import {
  Card,
  CardHeader,
  CardBody,
  Button,
  Avatar,
  Chip,
  Tabs,
  Tab,
  Spinner,
} from "@nextui-org/react";
import { UserPlus, UserMinus, Users } from "lucide-react";
import { apiService, UserProfile, UserDto } from "../services/apiService";
import { useAuth } from "../components/AuthContext";

const UserProfilePage: React.FC = () => {
  const { userId } = useParams<{ userId: string }>();
  const { user: currentUser, isAuthenticated } = useAuth();
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [followers, setFollowers] = useState<UserDto[]>([]);
  const [following, setFollowing] = useState<UserDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [followLoading, setFollowLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [selectedTab, setSelectedTab] = useState("followers");

  const isOwnProfile = currentUser?.id === userId;

  const fetchProfile = async () => {
    if (!userId) return;
    try {
      setLoading(true);
      const [profileData, followersData, followingData] = await Promise.all([
        apiService.getUserProfile(userId),
        apiService.getUserFollowers(userId),
        apiService.getUserFollowing(userId),
      ]);
      console.log("Profile data received:", profileData);
      setProfile(profileData);
      setFollowers(followersData);
      setFollowing(followingData);
      setError(null);
    } catch (err) {
      setError("Failed to load user profile.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchProfile();
  }, [userId, isAuthenticated]);

  const handleFollow = async () => {
    if (!userId || !profile) return;
    try {
      setFollowLoading(true);
      if (profile.isFollowing) {
        await apiService.unfollowUser(userId);
      } else {
        await apiService.followUser(userId);
      }
      // Refetch profile to get accurate state from server
      const updatedProfile = await apiService.getUserProfile(userId);
      setProfile(updatedProfile);
      const updatedFollowers = await apiService.getUserFollowers(userId);
      setFollowers(updatedFollowers);
    } catch (err) {
      setError("Failed to update follow status.");
    } finally {
      setFollowLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center min-h-[400px]">
        <Spinner size="lg" />
      </div>
    );
  }

  if (error || !profile) {
    return (
      <div className="max-w-4xl mx-auto px-4">
        <Card>
          <CardBody>
            <p className="text-danger text-center">
              {error || "User not found"}
            </p>
          </CardBody>
        </Card>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto px-4 space-y-6">
      <Card>
        <CardHeader className="flex flex-col items-center gap-4 pb-0">
          <Avatar
            name={profile.name}
            size="lg"
            className="w-24 h-24 text-large"
          />
          <div className="text-center">
            <h1 className="text-2xl font-bold">{profile.name}</h1>
            <p className="text-default-500">{profile.email}</p>
            <Chip
              color={profile.role === "ADMIN" ? "warning" : "default"}
              variant="flat"
              size="sm"
              className="mt-2"
            >
              {profile.role}
            </Chip>
          </div>
        </CardHeader>

        <CardBody className="flex flex-col items-center gap-4">
          <div className="flex gap-8 text-center">
            <div>
              <p className="text-2xl font-bold">{profile.followersCount}</p>
              <p className="text-default-500 text-sm">Followers</p>
            </div>
            <div>
              <p className="text-2xl font-bold">{profile.followingCount}</p>
              <p className="text-default-500 text-sm">Following</p>
            </div>
          </div>

          {isAuthenticated && !isOwnProfile && (
            <Button
              color={profile.isFollowing ? "default" : "primary"}
              variant={profile.isFollowing ? "bordered" : "solid"}
              startContent={
                profile.isFollowing ? (
                  <UserMinus size={18} />
                ) : (
                  <UserPlus size={18} />
                )
              }
              onPress={handleFollow}
              isLoading={followLoading}
            >
              {profile.isFollowing ? "Unfollow" : "Follow"}
            </Button>
          )}
        </CardBody>
      </Card>

      <Card>
        <CardBody>
          <Tabs
            selectedKey={selectedTab}
            onSelectionChange={(key) => setSelectedTab(key as string)}
            variant="underlined"
            classNames={{
              tabList: "gap-6",
              cursor: "w-full bg-primary",
            }}
          >
            <Tab
              key="followers"
              title={
                <div className="flex items-center gap-2">
                  <Users size={16} />
                  <span>Followers ({followers.length})</span>
                </div>
              }
            >
              <div className="mt-4 space-y-2">
                {followers.length === 0 ? (
                  <p className="text-center text-default-500 py-4">
                    No followers yet
                  </p>
                ) : (
                  followers.map((follower) => (
                    <div
                      key={follower.id}
                      className="flex items-center gap-3 p-3 rounded-lg hover:bg-default-100 cursor-pointer"
                      onClick={() =>
                        (window.location.href = `/user/${follower.id}`)
                      }
                    >
                      <Avatar name={follower.name} size="sm" />
                      <div>
                        <p className="font-medium">{follower.name}</p>
                        <p className="text-small text-default-500">
                          {follower.email}
                        </p>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </Tab>
            <Tab
              key="following"
              title={
                <div className="flex items-center gap-2">
                  <Users size={16} />
                  <span>Following ({following.length})</span>
                </div>
              }
            >
              <div className="mt-4 space-y-2">
                {following.length === 0 ? (
                  <p className="text-center text-default-500 py-4">
                    Not following anyone yet
                  </p>
                ) : (
                  following.map((user) => (
                    <div
                      key={user.id}
                      className="flex items-center gap-3 p-3 rounded-lg hover:bg-default-100 cursor-pointer"
                      onClick={() =>
                        (window.location.href = `/user/${user.id}`)
                      }
                    >
                      <Avatar name={user.name} size="sm" />
                      <div>
                        <p className="font-medium">{user.name}</p>
                        <p className="text-small text-default-500">
                          {user.email}
                        </p>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </Tab>
          </Tabs>
        </CardBody>
      </Card>
    </div>
  );
};

export default UserProfilePage;
