import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { Card, CardHeader, CardBody, Button, Input } from "@nextui-org/react";
import { User, Save } from "lucide-react";
import { apiService } from "../services/apiService";
import { useAuth } from "../components/AuthContext";

const ProfilePage: React.FC = () => {
  const navigate = useNavigate();
  const { user, updateUser } = useAuth();
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  useEffect(() => {
    if (user) {
      setName(user.name);
      setEmail(user.email);
    }
  }, [user]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSuccess(null);

    if (!name.trim()) {
      setError("Name is required");
      return;
    }

    if (name.trim().length < 2) {
      setError("Name must be at least 2 characters");
      return;
    }

    try {
      setIsLoading(true);
      const updatedUser = await apiService.updateProfile({ name: name.trim() });
      updateUser(updatedUser);
      setSuccess("Profile updated successfully!");
    } catch (err: any) {
      setError(err.message || "Failed to update profile. Please try again.");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="max-w-2xl mx-auto px-4">
      <Card>
        <CardHeader className="flex gap-3">
          <User size={24} />
          <h1 className="text-2xl font-bold">Edit Profile</h1>
        </CardHeader>

        <CardBody>
          <form onSubmit={handleSubmit} className="space-y-6">
            {error && (
              <div className="p-4 text-red-500 bg-red-50 rounded-lg">
                {error}
              </div>
            )}

            {success && (
              <div className="p-4 text-green-500 bg-green-50 rounded-lg">
                {success}
              </div>
            )}

            <Input
              label="Name"
              placeholder="Enter your name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              isRequired
              startContent={<User size={16} className="text-default-400" />}
            />

            <Input
              label="Email"
              value={email}
              isReadOnly
              isDisabled
              description="Email cannot be changed"
            />

            <div className="flex gap-3 justify-end">
              <Button variant="flat" onClick={() => navigate(-1)}>
                Cancel
              </Button>
              <Button
                type="submit"
                color="primary"
                isLoading={isLoading}
                startContent={!isLoading && <Save size={16} />}
              >
                Save Changes
              </Button>
            </div>
          </form>
        </CardBody>
      </Card>
    </div>
  );
};

export default ProfilePage;
