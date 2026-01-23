import React, { useEffect, useState } from "react";
import {
  Card,
  CardHeader,
  CardBody,
  Table,
  TableHeader,
  TableColumn,
  TableBody,
  TableRow,
  TableCell,
  Button,
  Input,
  Modal,
  ModalContent,
  ModalHeader,
  ModalBody,
  ModalFooter,
  useDisclosure,
  Chip,
} from "@nextui-org/react";
import { Search, Trash2, Edit2, Users } from "lucide-react";
import { apiService, UserDto } from "../services/apiService";

const AdminUsersPage: React.FC = () => {
  const [users, setUsers] = useState<UserDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedUser, setSelectedUser] = useState<UserDto | null>(null);
  const [editName, setEditName] = useState("");

  const deleteModal = useDisclosure();
  const editModal = useDisclosure();

  const fetchUsers = async (search?: string) => {
    try {
      setLoading(true);
      const response = await apiService.getUsers(search);
      setUsers(response);
      setError(null);
    } catch (err) {
      setError("Failed to load users. Please try again later.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const handleSearch = () => {
    fetchUsers(searchQuery || undefined);
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === "Enter") {
      handleSearch();
    }
  };

  const openDeleteModal = (user: UserDto) => {
    setSelectedUser(user);
    deleteModal.onOpen();
  };

  const openEditModal = (user: UserDto) => {
    setSelectedUser(user);
    setEditName(user.name);
    editModal.onOpen();
  };

  const handleDelete = async () => {
    if (!selectedUser) return;
    try {
      await apiService.deleteUser(selectedUser.id);
      setUsers(users.filter((u) => u.id !== selectedUser.id));
      deleteModal.onClose();
      setSelectedUser(null);
    } catch (err) {
      setError("Failed to delete user. Please try again.");
    }
  };

  const handleEdit = async () => {
    if (!selectedUser || !editName.trim()) return;
    try {
      const updatedUser = await apiService.updateUser(selectedUser.id, {
        name: editName.trim(),
      });
      setUsers(users.map((u) => (u.id === selectedUser.id ? updatedUser : u)));
      editModal.onClose();
      setSelectedUser(null);
      setEditName("");
    } catch (err) {
      setError("Failed to update user. Please try again.");
    }
  };

  return (
    <div className="max-w-6xl mx-auto px-4">
      <Card>
        <CardHeader className="flex flex-col items-start gap-3">
          <div className="flex items-center gap-2">
            <Users size={24} />
            <h1 className="text-2xl font-bold">User Management</h1>
          </div>
          <div className="flex gap-2 w-full max-w-md">
            <Input
              placeholder="Search by name or email..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              onKeyDown={handleKeyPress}
              startContent={<Search size={18} className="text-default-400" />}
              className="flex-1"
            />
            <Button color="primary" onPress={handleSearch}>
              Search
            </Button>
          </div>
        </CardHeader>

        <CardBody>
          {error && (
            <div className="mb-4 p-4 text-red-500 bg-red-50 rounded-lg">
              {error}
            </div>
          )}

          <Table aria-label="Users table">
            <TableHeader>
              <TableColumn>NAME</TableColumn>
              <TableColumn>EMAIL</TableColumn>
              <TableColumn>ROLE</TableColumn>
              <TableColumn>ACTIONS</TableColumn>
            </TableHeader>
            <TableBody isLoading={loading} emptyContent="No users found.">
              {users.map((user) => (
                <TableRow key={user.id}>
                  <TableCell>{user.name}</TableCell>
                  <TableCell>{user.email}</TableCell>
                  <TableCell>
                    <Chip
                      color={user.role === "ADMIN" ? "warning" : "default"}
                      variant="flat"
                      size="sm"
                    >
                      {user.role}
                    </Chip>
                  </TableCell>
                  <TableCell>
                    <div className="flex gap-2">
                      <Button
                        isIconOnly
                        size="sm"
                        variant="light"
                        color="primary"
                        onPress={() => openEditModal(user)}
                      >
                        <Edit2 size={16} />
                      </Button>
                      <Button
                        isIconOnly
                        size="sm"
                        variant="light"
                        color="danger"
                        onPress={() => openDeleteModal(user)}
                      >
                        <Trash2 size={16} />
                      </Button>
                    </div>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardBody>
      </Card>

      {/* Delete Confirmation Modal */}
      <Modal isOpen={deleteModal.isOpen} onClose={deleteModal.onClose}>
        <ModalContent>
          <ModalHeader>Confirm Delete</ModalHeader>
          <ModalBody>
            <p>
              Are you sure you want to delete the user{" "}
              <strong>{selectedUser?.name}</strong> ({selectedUser?.email})?
            </p>
            <p className="text-small text-danger">
              This action cannot be undone. All posts and comments by this user
              will also be affected.
            </p>
          </ModalBody>
          <ModalFooter>
            <Button variant="light" onPress={deleteModal.onClose}>
              Cancel
            </Button>
            <Button color="danger" onPress={handleDelete}>
              Delete User
            </Button>
          </ModalFooter>
        </ModalContent>
      </Modal>

      {/* Edit User Modal */}
      <Modal isOpen={editModal.isOpen} onClose={editModal.onClose}>
        <ModalContent>
          <ModalHeader>Edit User</ModalHeader>
          <ModalBody>
            <Input
              label="Name"
              value={editName}
              onChange={(e) => setEditName(e.target.value)}
              placeholder="Enter user name"
            />
            <p className="text-small text-default-500">
              Email: {selectedUser?.email}
            </p>
          </ModalBody>
          <ModalFooter>
            <Button variant="light" onPress={editModal.onClose}>
              Cancel
            </Button>
            <Button
              color="primary"
              onPress={handleEdit}
              isDisabled={!editName.trim()}
            >
              Save Changes
            </Button>
          </ModalFooter>
        </ModalContent>
      </Modal>
    </div>
  );
};

export default AdminUsersPage;
